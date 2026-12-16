/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno.comps;

import montiarc.lang.protocols.tcp.ServicePrimitive;
import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.PDUType;
import montiarc.lang.protocols.tcp.SpType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * This component represents the sender and receiver of the New Reno protocol.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param initSsthresh The initial slow start threshold value.
 * @param rwnd The receiver window size.
 */
component SenderReceiver<K, V>(int initSsthresh, int rwnd) {
  port in ServicePrimitive<K> command;
  port in PDU<V> pduIn;
  port in int timeoutSignal;
  port out ServicePrimitive<V> response;
  port out PDU<K> pduOut;
  port out int sentSeq;
  port out int ackedSeqNum;

  // received data, not sent yet
  List<K> dataBuffer = ArrayList.ArrayList();
  // sent data, not acknowledged yet
  List<PDU<K>> unAckedPdus = ArrayList.ArrayList();
  // Congestion Window
  int cwnd = 1;
  // Slow Start Threshold
  int ssthresh = initSsthresh;
  int seq = 1;
  int ackedSeq = 0;
  int expectedSeq = 1;
  int dupAcks = 0;
  boolean fastRetransmit = false;

  automaton {
    initial state Idle;
    state SynSent;
    state SynReceived;
    state SimSynReceived;
    state SynAckAckReceived;
    state SimSynAckReceived;
    state SlowStart;
    state CongestionAvoidance;
    state FastRecovery;
    state FinSent;
    state FinAckReceived;
    state FinReceived;

    Idle -> SynSent [command.spType == SpType.CON_REQ] command / {
      // send SYN
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYN;
      pduOut = pdu;
      sentSeq = seq;
    }

    SynSent -> SynSent timeoutSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYN;
      pduOut = pdu;
      sentSeq = seq;
    }

    SynSent -> SlowStart [pduIn.pduType == PDUType.SYNACK && pduIn.seq == null] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACK;
      pduOut = pdu;
      ServicePrimitive<V> con_conf = ServicePrimitive.ServicePrimitive();
      con_conf.spType = SpType.CON_CONF;
      response = con_conf;
    }

    SynSent -> SimSynReceived [pduIn.pduType == PDUType.SYNACK && pduIn.seq != null] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pdu.seq = Optional.of(-1);
      pduOut = pdu;
    }

    Idle -> SynReceived [pduIn.pduType == PDUType.SYN] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pduOut = pdu;
      sentSeq = seq;
    }

    SynReceived -> SynReceived timeoutSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pduOut = pdu;
      sentSeq = seq;
    }

    SynReceived -> SynAckAckReceived [pduIn.pduType == PDUType.ACK && pduIn.seq == null] pduIn / {
      ServicePrimitive<V> con_ind = ServicePrimitive.ServicePrimitive();
      con_ind.spType = SpType.CON_IND;
      response = con_ind;
    }

    SynReceived -> SynReceived [pduIn.pduType == PDUType.DT] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pduOut = pdu;
    }

    SynAckAckReceived -> SlowStart [command.spType == SpType.CON_RSP] command / {
    }

    // Simutaneous Open
    SynSent -> SimSynReceived [pduIn.pduType == PDUType.SYN] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pdu.seq = Optional.of(-1);
      pduOut = pdu;
      sentSeq = seq;
    }

    SimSynReceived -> SimSynReceived timeoutSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pdu.seq = Optional.of(-1);
      pduOut = pdu;
      sentSeq = seq;
    }

    SimSynReceived -> SlowStart [pduIn.pduType == PDUType.SYNACK||pduIn.pduType == PDUType.ACK] pduIn / {
      ServicePrimitive<V> con_conf = ServicePrimitive.ServicePrimitive();
      con_conf.spType = SpType.CON_CONF;
      response = con_conf;
    }

    SimSynReceived -> SimSynReceived [pduIn.pduType == PDUType.DT] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.SYNACK;
      pduOut = pdu;
    }

    // Data Transfer
    // Slow Start Phase
    SlowStart -> SlowStart [pduIn.pduType == PDUType.SYNACK] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACK;
      pduOut = pdu;
      if(unAckedPdus.size() > 0) {
        pdu = unAckedPdus.get(0);
      }
    }

    SlowStart -> SlowStart [command.spType == SpType.DT_REQ] command / {
      if(unAckedPdus.size() < cwnd && unAckedPdus.size() < rwnd) {
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.DT;
        pdu.data = command.data;
        pdu.seq = Optional.of(seq);
        pduOut = pdu;
        unAckedPdus.add(pdu);
        sentSeq = seq;
        seq = seq + 1;
      }
      else {
        // buffer data
        dataBuffer.add(command.data.get());
      }
    }

    SlowStart -> SlowStart [pduIn.pduType == PDUType.DT] pduIn / {
      if(pduIn.seq.get() == expectedSeq) {
        ServicePrimitive<V> dt_ind = ServicePrimitive.ServicePrimitive();
        dt_ind.spType = SpType.DT_IND;
        dt_ind.data = pduIn.data;
        response = dt_ind;
        expectedSeq = expectedSeq + 1;
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
      else {
        // Send DUPACK for out of order pdus
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
    }

    SlowStart -> SlowStart [pduIn.pduType == PDUType.ACK && cwnd < ssthresh && pduIn.seq != null && fastRetransmit == false] pduIn / {
      if(pduIn.seq.get() >= ackedSeq + 2) {
        cwnd = cwnd * 2;
        int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
        ackedSeq = pduIn.seq.get() - 1;
        ackedSeqNum = ackedSeq;
        int size = unAckedPdus.size();
        List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() > ackedSeq) {
            tmpBuffer.add(unAckedPdus.get(i));
          }
        }
        unAckedPdus = tmpBuffer;
        for(int i = 0; i < freedCapacity; i++) {
          if(dataBuffer.size() > 0) {
            PDU<K> pdu = PDU.PDU();
            pdu.pduType = PDUType.DT;
            pdu.data = Optional.of(dataBuffer.get(0));
            pdu.seq = Optional.of(seq);
            pduOut = pdu;
            unAckedPdus.add(pdu);
            sentSeq = seq;
            seq = seq + 1;
            dataBuffer.remove(0);
          }
        }
      }
      else {
        dupAcks = dupAcks + 1;
        if(dupAcks == 3) {
          fastRetransmit = true;
          ssthresh = Math.max(cwnd / 2, 2);
          cwnd = ssthresh + 3;
          dupAcks = 0;
          if(unAckedPdus.size() > 0) {
            int size = unAckedPdus.size();
            for(int i = 0; i < size; i++) {
              if(unAckedPdus.get(i).seq.get() == pduIn.seq.get()) {
                pduOut = unAckedPdus.get(i);
                sentSeq = unAckedPdus.get(i).seq.get();
              }
            }
          }
        }
      }
    }

    SlowStart -> FastRecovery [pduIn.pduType == PDUType.ACK && fastRetransmit == true && !(pduIn.seq.get() >= ackedSeq + 2)] pduIn / {
      fastRetransmit = false;
      cwnd = cwnd + 1;
    }

    SlowStart -> CongestionAvoidance  [pduIn.pduType == PDUType.ACK && fastRetransmit == true && pduIn.seq.get() >= ackedSeq + 2] pduIn / {
      cwnd = cwnd + 1;
      fastRetransmit = false;
      int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
      ackedSeq = pduIn.seq.get() - 1;
      ackedSeqNum = ackedSeq;
      int size = unAckedPdus.size();
      List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
      for(int i = 0; i < size; i++) {
        if(unAckedPdus.get(i).seq.get() > ackedSeq) {
          tmpBuffer.add(unAckedPdus.get(i));
        }
      }
      unAckedPdus = tmpBuffer;
      for(int i = 0; i < freedCapacity; i++) {
        if(dataBuffer.size() > 0) {
          PDU<K> pdu = PDU.PDU();
          pdu.pduType = PDUType.DT;
          pdu.data = Optional.of(dataBuffer.get(0));
          pdu.seq = Optional.of(seq);
          pduOut = pdu;
          unAckedPdus.add(pdu);
          sentSeq = seq;
          seq = seq + 1;
          dataBuffer.remove(0);
        }
      }
    }

    SlowStart -> SlowStart timeoutSignal / {
      ssthresh = Math.max(cwnd / 2, 2);
      cwnd = 1;
      if(unAckedPdus.size() > 0) {
        int size = unAckedPdus.size();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() == timeoutSignal) {
            pduOut = unAckedPdus.get(i);
            sentSeq = unAckedPdus.get(i).seq.get();
          }
        }
      }
    }

    // Congestion Avoidance Phase
    CongestionAvoidance -> CongestionAvoidance [command.spType == SpType.DT_REQ] command / {
      if(unAckedPdus.size() < cwnd && unAckedPdus.size() < rwnd) {
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.DT;
        pdu.data = command.data;
        pdu.seq = Optional.of(seq);
        pduOut = pdu;
        unAckedPdus.add(pdu);
        seq = seq + 1;
      }
      else {
        // buffer data
        dataBuffer.add(command.data.get());
      }
    }

    SlowStart -> CongestionAvoidance  [pduIn.pduType == PDUType.ACK && cwnd >= ssthresh && pduIn.seq != null && fastRetransmit == false] pduIn / {
      if(pduIn.seq.get() >= ackedSeq + 2) {
        cwnd = cwnd + 1;
        int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
        ackedSeq = pduIn.seq.get() - 1;
        ackedSeqNum = ackedSeq;
        int size = unAckedPdus.size();
        List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() > ackedSeq) {
            tmpBuffer.add(unAckedPdus.get(i));
          }
        }
        unAckedPdus = tmpBuffer;
        for(int i = 0; i < freedCapacity; i++) {
          if(dataBuffer.size() > 0) {
            PDU<K> pdu = PDU.PDU();
            pdu.pduType = PDUType.DT;
            pdu.data = Optional.of(dataBuffer.get(0));
            pdu.seq = Optional.of(seq);
            pduOut = pdu;
            unAckedPdus.add(pdu);
            sentSeq = seq;
            seq = seq + 1;
            dataBuffer.remove(0);
          }
        }
      }
      else{
        dupAcks = dupAcks + 1;
        if(dupAcks == 3) {
          fastRetransmit = true;
          ssthresh = Math.max(cwnd / 2, 2);
          cwnd = ssthresh + 3;
          dupAcks = 0;
          if(unAckedPdus.size() > 0) {
            int size = unAckedPdus.size();
            for(int i = 0; i < size; i++) {
              if(unAckedPdus.get(i).seq.get() == pduIn.seq.get()) {
                pduOut = unAckedPdus.get(i);
                sentSeq = unAckedPdus.get(i).seq.get();
              }
            }
          }
        }
      }
    }

    CongestionAvoidance -> CongestionAvoidance  [pduIn.pduType == PDUType.ACK && pduIn.seq != null && cwnd >= ssthresh && fastRetransmit == false] pduIn / {
      if(pduIn.seq.get() >= ackedSeq + 2) {
        cwnd = cwnd + 1;
        int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
        ackedSeq = pduIn.seq.get() - 1;
        ackedSeqNum = ackedSeq;
        int size = unAckedPdus.size();
        List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() > ackedSeq) {
            tmpBuffer.add(unAckedPdus.get(i));
          }
        }
        unAckedPdus = tmpBuffer;
        for(int i = 0; i < freedCapacity; i++) {
          if(dataBuffer.size() > 0) {
            PDU<K> pdu = PDU.PDU();
            pdu.pduType = PDUType.DT;
            pdu.data = Optional.of(dataBuffer.get(0));
            pdu.seq = Optional.of(seq);
            pduOut = pdu;
            unAckedPdus.add(pdu);
            sentSeq = seq;
            seq = seq + 1;
            dataBuffer.remove(0);
          }
        }
      }
      else{
        dupAcks = dupAcks + 1;
        if(dupAcks == 3) {
          fastRetransmit = true;
          ssthresh = Math.max(cwnd / 2, 2);
          cwnd = ssthresh + 3;
          dupAcks = 0;
          int size = unAckedPdus.size();
          if(unAckedPdus.size() > 0) {
            for(int i = 0; i < size; i++) {
              if(unAckedPdus.get(i).seq.get() == pduIn.seq.get()) {
                pduOut = unAckedPdus.get(i);
                sentSeq = unAckedPdus.get(i).seq.get();
              }
            }
          }
        }
      }
    }

    CongestionAvoidance -> CongestionAvoidance [pduIn.pduType == PDUType.DT] pduIn / {
      if(pduIn.seq.get() == expectedSeq) {
        ServicePrimitive<V> dt_ind = ServicePrimitive.ServicePrimitive();
        dt_ind.spType = SpType.DT_IND;
        dt_ind.data = pduIn.data;
        response = dt_ind;
        expectedSeq = expectedSeq + 1;
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
      else {
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
    }

    CongestionAvoidance -> SlowStart timeoutSignal / {
      ssthresh = Math.max(cwnd / 2, 2);
      cwnd = 1;
      if(unAckedPdus.size() > 0) {
        int size = unAckedPdus.size();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() == timeoutSignal) {
            pduOut = unAckedPdus.get(i);
            sentSeq = unAckedPdus.get(i).seq.get();
          }
        }
      }
    }

    CongestionAvoidance -> FastRecovery [pduIn.pduType == PDUType.ACK && fastRetransmit == true && !(pduIn.seq.get() >= ackedSeq + 2)] pduIn / {
      fastRetransmit = false;
      cwnd = cwnd + 1;
    }

    CongestionAvoidance -> CongestionAvoidance  [pduIn.pduType == PDUType.ACK && fastRetransmit == true && pduIn.seq.get() >= ackedSeq + 2] pduIn / {
      cwnd = cwnd + 1;
      fastRetransmit = false;
      int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
      ackedSeq = pduIn.seq.get() - 1;
      ackedSeqNum = ackedSeq;
      int size = unAckedPdus.size();
      List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
      for(int i = 0; i < size; i++) {
        if(unAckedPdus.get(i).seq.get() > ackedSeq) {
          tmpBuffer.add(unAckedPdus.get(i));
        }
      }
      unAckedPdus = tmpBuffer;
      for(int i = 0; i < freedCapacity; i++) {
        if(dataBuffer.size() > 0) {
          PDU<K> pdu = PDU.PDU();
          pdu.pduType = PDUType.DT;
          pdu.data = Optional.of(dataBuffer.get(0));
          pdu.seq = Optional.of(seq);
          pduOut = pdu;
          unAckedPdus.add(pdu);
          sentSeq = seq;
          seq = seq + 1;
          dataBuffer.remove(0);
        }
      }
    }

    // Fast Recovery Phase
    FastRecovery -> FastRecovery [command.spType == SpType.DT_REQ] command / {
      dataBuffer.add(command.data.get());
    }

    FastRecovery -> FastRecovery [pduIn.pduType == PDUType.DT] pduIn / {
      if(pduIn.seq.get() == expectedSeq) {
        ServicePrimitive<V> dt_ind = ServicePrimitive.ServicePrimitive();
        dt_ind.spType = SpType.DT_IND;
        dt_ind.data = pduIn.data;
        response = dt_ind;
        expectedSeq = expectedSeq + 1;
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
      else {
        PDU<K> pdu = PDU.PDU();
        pdu.pduType = PDUType.ACK;
        pdu.seq = Optional.of(expectedSeq);
        pduOut = pdu;
      }
    }

    FastRecovery -> FastRecovery [pduIn.pduType == PDUType.ACK && !(pduIn.seq.get() == ackedSeq + 2)] pduIn / {
      fastRetransmit = false;
      cwnd = cwnd + 1;
    }

    FastRecovery -> FastRecovery [pduIn.pduType == PDUType.ACK && (pduIn.seq.get() == ackedSeq + 2) && pduIn.seq.get() < seq] pduIn / {
      fastRetransmit = false;
      cwnd = cwnd + 1;
      if(unAckedPdus.size() > 0) {
        int unAckedCount = unAckedPdus.size();
        for(int i = 0; i < unAckedCount; i++) {
          if(unAckedPdus.get(i).seq.get() == pduIn.seq.get()) {
            pduOut = unAckedPdus.get(i);
            sentSeq = unAckedPdus.get(i).seq.get();
          }
        }
      }
      int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
      ackedSeq = pduIn.seq.get() - 1;
      ackedSeqNum = ackedSeq;
      int size = unAckedPdus.size();
      List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
      for(int i = 0; i < size; i++) {
        if(unAckedPdus.get(i).seq.get() > ackedSeq) {
          tmpBuffer.add(unAckedPdus.get(i));
        }
      }
      unAckedPdus = tmpBuffer;
    }

    FastRecovery -> CongestionAvoidance [pduIn.pduType == PDUType.ACK && pduIn.seq.get() == ackedSeq + 2 && pduIn.seq.get() == seq] pduIn / {
      cwnd = cwnd + 1;
      int freedCapacity = pduIn.seq.get() - ackedSeq - 1;
      ackedSeq = pduIn.seq.get() - 1;
      ackedSeqNum = ackedSeq;
      int size = unAckedPdus.size();
      List<PDU<K>> tmpBuffer = ArrayList.ArrayList();
      for(int i = 0; i < size; i++) {
        if(unAckedPdus.get(i).seq.get() > ackedSeq) {
          tmpBuffer.add(unAckedPdus.get(i));
        }
      }
      unAckedPdus = tmpBuffer;
      for(int i = 0; i < freedCapacity; i++) {
        if(dataBuffer.size() > 0) {
          PDU<K> pdu = PDU.PDU();
          pdu.pduType = PDUType.DT;
          pdu.data = Optional.of(dataBuffer.get(0));
          pdu.seq = Optional.of(seq);
          pduOut = pdu;
          unAckedPdus.add(pdu);
          sentSeq = seq;
          seq = seq + 1;
          dataBuffer.remove(0);
        }
      }
    }

    FastRecovery -> SlowStart timeoutSignal / {
      ssthresh = Math.max(cwnd / 2, 2);
      cwnd = 1;
      if(unAckedPdus.size() > 0) {
        int size = unAckedPdus.size();
        for(int i = 0; i < size; i++) {
          if(unAckedPdus.get(i).seq.get() == timeoutSignal) {
            pduOut = unAckedPdus.get(i);
            sentSeq = unAckedPdus.get(i).seq.get();
          }
        }
      }
    }

    //Disconnection Phase
    // Sender side
    SlowStart -> FinSent [command.spType == SpType.DIS_REQ] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FIN;
      pduOut = pdu;
      sentSeq = seq;
    }

    CongestionAvoidance -> FinSent [command.spType == SpType.DIS_REQ] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FIN;
      pduOut = pdu;
      sentSeq = seq;
    }

    FinSent -> FinSent timeoutSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FIN;
      pduOut = pdu;
      sentSeq = seq;
    }

    FinSent -> Idle [pduIn.pduType == PDUType.FINACK] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FIN;
      pduOut = pdu;
    }

    // Receiver side
    SlowStart -> Idle [pduIn.pduType == PDUType.FIN] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FINACK;
      pduOut = pdu;
      ServicePrimitive<V> dis_ind = ServicePrimitive.ServicePrimitive();
      dis_ind.spType = SpType.DIS_IND;
      response = dis_ind;
    }

    CongestionAvoidance -> Idle [pduIn.pduType == PDUType.FIN] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FINACK;
      pduOut = pdu;
      ServicePrimitive<V> dis_ind = ServicePrimitive.ServicePrimitive();
      dis_ind.spType = SpType.DIS_IND;
      response = dis_ind;
    }

    Idle -> Idle [pduIn.pduType == PDUType.FIN] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.FINACK;
      pduOut = pdu;
    }
  }
}
