/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.SpType;
import montiarc.lang.protocols.abracadabra.PDUType;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

/**
 * This component represents the sender and receiver of the Abracadabra protocol.
 * It handles the sending and receiving of messages, as well as the retransmission
 * of messages if no acknowledgment is received.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param maxRetransmissionTimes The maximum number of retransmissions for a message.
 */
component SenderReceiver<K, V>(int maxRetransmissionTimes) {
  port in ServicePrimitive<K> command;
  port in PDU<V> pduIn;
  port in boolean timerSignal;
  port out ServicePrimitive<V> response;
  port out PDU<K> pduOut;
  port out boolean startTimerSignal;

  // init local fields
  List<K> dataBuffer = ArrayList.ArrayList();
  boolean currentSeq = false;
  boolean expectedSeq = false;
  int retransmissionTimes = 1;
  PDU<K> unACKedPDU = PDU.PDU();

  automaton {
    initial state closed;
    state cr_sent;
    state cr_rcv;
    state send;
    state wait;
    state dr_sent;

    // Active Connection Establishment
    closed -> cr_sent [command.spType == SpType.CON_REQ && command.data == null] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.CONNECTIONREQUEST;
      pduOut = pdu;
      startTimerSignal = true;
    }

    cr_sent -> send [pduIn.pduType == PDUType.CONNECTIONCONFIRMATION] pduIn / {
      ServicePrimitive<V> con_conf = ServicePrimitive.ServicePrimitive();
      con_conf.spType = SpType.CON_CONF;
      response = con_conf;
      startTimerSignal = false;
      retransmissionTimes = 1;
    }

    cr_sent -> send [pduIn.pduType == PDUType.CONNECTIONREQUEST] pduIn / {
      ServicePrimitive<V> con_conf = ServicePrimitive.ServicePrimitive();
      con_conf.spType = SpType.CON_CONF;
      response = con_conf;
      startTimerSignal = false;
      retransmissionTimes = 1;
    }

    // retransmission of connection request when no confirmation is received
    cr_sent -> cr_sent [retransmissionTimes <= maxRetransmissionTimes] timerSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.CONNECTIONREQUEST;
      pduOut = pdu;
      retransmissionTimes = retransmissionTimes + 1;
    }

    cr_sent -> dr_sent [retransmissionTimes > maxRetransmissionTimes] timerSignal / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONREQUEST;
      pduOut = pdu;
      startTimerSignal = false;
    }

    //Passive Connection Establishment
    closed -> cr_rcv [pduIn.pduType == PDUType.CONNECTIONREQUEST] pduIn / {
      ServicePrimitive<V> con_ind = ServicePrimitive.ServicePrimitive();
      con_ind.spType = SpType.CON_IND;
      response = con_ind;
    }

    cr_rcv -> send [command.spType == SpType.CON_RSP] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.CONNECTIONCONFIRMATION;
      pduOut = pdu;
    }

    send -> send [pduIn.pduType == PDUType.CONNECTIONREQUEST] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.CONNECTIONCONFIRMATION;
      pduOut = pdu;
    }

    cr_rcv -> cr_rcv [pduIn.pduType == PDUType.CONNECTIONREQUEST] pduIn / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.CONNECTIONCONFIRMATION;
      pduOut = pdu;
    }

    // Data Transfer Phase

    // receiving data from peer entity
    // forward received data to the service unit
    send -> send [pduIn.pduType == PDUType.DATATRANSFER && pduIn.data != null && pduIn.seq.get() == expectedSeq] pduIn / {
      // Forward data to the service unit
      ServicePrimitive<V> dt_ind = ServicePrimitive.ServicePrimitive();
      dt_ind.spType = SpType.DT_IND;
      dt_ind.data = pduIn.data;
      response = dt_ind;
      // Send acknowledgement to peer entity
      expectedSeq = !expectedSeq;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACKNOWLEDGEMENT;
      pdu.seq = Optional.of(expectedSeq);
      pduOut = pdu;
    }

    send -> send [pduIn.pduType == PDUType.DATATRANSFER && pduIn.data != null && pduIn.seq.get() != expectedSeq] pduIn / {
      // Send acknowledgement to peer entity
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACKNOWLEDGEMENT;
      pdu.seq = Optional.of(expectedSeq);
      pduOut = pdu;
    }

    wait -> wait [pduIn.pduType == PDUType.DATATRANSFER && pduIn.data != null && pduIn.seq.get() != expectedSeq] pduIn / {
      // Send acknowledgement to peer entity
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACKNOWLEDGEMENT;
      pdu.seq = Optional.of(expectedSeq);
      pduOut = pdu;
    }

    wait -> wait [pduIn.pduType == PDUType.DATATRANSFER && pduIn.data != null && pduIn.seq.get() == expectedSeq] pduIn / {
      // Forward data to the service unit
      ServicePrimitive<V> dt_ind = ServicePrimitive.ServicePrimitive();
      dt_ind.spType = SpType.DT_IND;
      dt_ind.data = pduIn.data;
      response = dt_ind;
      // Send acknowledgement to peer entity
      expectedSeq = !expectedSeq;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.ACKNOWLEDGEMENT;
      pdu.seq = Optional.of(expectedSeq);
      pduOut = pdu;
    }

    // receiving data from peer entity with wrong sequence number leads to disconnection
    // sending data to peer entity
    send -> wait [command.spType == SpType.DT_REQ && command.data != null && dataBuffer.size() == 0] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DATATRANSFER;
      pdu.data = command.data;
      pdu.seq = Optional.of(currentSeq);
      unACKedPDU = pdu;
      pduOut = pdu;
      startTimerSignal = true;
    }

    // buffer data while waiting for acknowledgement
    wait -> wait [command.spType == SpType.DT_REQ && command.data != null] command / {
      dataBuffer.add(command.data.get());
    }

    wait -> wait [pduIn.pduType == PDUType.ACKNOWLEDGEMENT && pduIn.seq.get() == !currentSeq && dataBuffer.size() != 0] pduIn / {
      currentSeq = !currentSeq;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DATATRANSFER;
      pdu.data = Optional.of(dataBuffer.get(0));
      pdu.seq = Optional.of(currentSeq);
      unACKedPDU = pdu;
      pduOut = pdu;
      startTimerSignal = true;
      retransmissionTimes = 1;
      dataBuffer.remove(0);
    }

    wait -> send [pduIn.pduType == PDUType.ACKNOWLEDGEMENT && pduIn.seq.get() == !currentSeq && dataBuffer.size() == 0] pduIn / {
      currentSeq = !currentSeq;
      startTimerSignal = false;
      retransmissionTimes = 1;
    }

    // retransmission of data when no acknowledgement is received
    wait -> wait [retransmissionTimes <= maxRetransmissionTimes] timerSignal / {
      pduOut = unACKedPDU;
      retransmissionTimes = retransmissionTimes + 1;
    }

    wait -> dr_sent [retransmissionTimes > maxRetransmissionTimes] timerSignal / {
      // Send Disconnection request to peer entity
      // reset expectedSeq
      expectedSeq = false;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONREQUEST;
      pduOut = pdu;
      startTimerSignal = false;
      retransmissionTimes = 1;
    }

    // Disconnection Phase
    send -> dr_sent [command.spType == SpType.DIS_REQ] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONREQUEST;
      pduOut = pdu;
    }

    wait -> dr_sent [command.spType == SpType.DIS_REQ] command / {
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONREQUEST;
      pduOut = pdu;
    }

    dr_sent -> closed [pduIn.pduType == PDUType.DISCONNECTIONCONFIRMATION] pduIn / {
      ServicePrimitive<V> dis_conf = ServicePrimitive.ServicePrimitive();
      dis_conf.spType = SpType.DIS_IND;
      response = dis_conf;
      expectedSeq = false;
      currentSeq = false;
    }

    send -> closed [pduIn.pduType == PDUType.DISCONNECTIONREQUEST] pduIn / {
      ServicePrimitive<V> dis_ind = ServicePrimitive.ServicePrimitive();
      dis_ind.spType = SpType.DIS_IND;
      response = dis_ind;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONCONFIRMATION;
      pduOut = pdu;
      expectedSeq = false;
      currentSeq = false;
    }

    wait -> closed [pduIn.pduType == PDUType.DISCONNECTIONREQUEST] pduIn / {
      ServicePrimitive<V> dis_ind = ServicePrimitive.ServicePrimitive();
      dis_ind.spType = SpType.DIS_IND;
      response = dis_ind;
      PDU<K> pdu = PDU.PDU();
      pdu.pduType = PDUType.DISCONNECTIONCONFIRMATION;
      pduOut = pdu;
      expectedSeq = false;
      currentSeq = false;
    }
  }
}
