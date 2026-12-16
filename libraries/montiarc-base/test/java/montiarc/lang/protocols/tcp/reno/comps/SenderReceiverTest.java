/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.reno.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.ServicePrimitive;
import montiarc.lang.protocols.tcp.SpType;
import montiarc.lang.protocols.tcp.PDUType;
import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SenderReceiverTest {

  @Test
  public void testSenderReceiver() {
   SenderReceiverComp<Integer, Integer> sut = new SenderReceiverCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100)
           .setName("sut").build();
   PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
   PortObserver<ServicePrimitive<Integer>> port_spOut = new PortObserver<>();
   sut.port_pduOut().connect(port_pduOut);
   sut.port_response().connect(port_spOut);

   ServicePrimitive<Integer> sp1 = new ServicePrimitive<>();
   sp1.spType = SpType.CON_REQ;
   sut.port_command().receive(Message.of(sp1));
   sut.runToCompletion();

   PDU<Integer> pdu1 = new PDU<>();
   pdu1.pduType = PDUType.SYNACK;
   sut.port_pduIn().receive(Message.of(pdu1));
   sut.runToCompletion();
   
   for (int i = 1; i < 10; i++) {
     ServicePrimitive<Integer> sp = new ServicePrimitive<>();
     sp.spType = SpType.DT_REQ;
     sp.data = Optional.of(i);
     sut.port_command().receive(Message.of(sp));
     sut.runToCompletion();
     PDU<Integer> pdu = new PDU<>();
     pdu.pduType = PDUType.ACK;
     pdu.seq = Optional.of(i + 1);
     sut.port_pduIn().receive(Message.of(pdu));
     sut.runToCompletion();
   }
   
   List<PDU<Integer>> observedPduOut = port_pduOut.getObservedValues();
   assertEquals(11, observedPduOut.size());
 }

  @Test
  public void testSenderReceiverFastRetransmit() {
    SenderReceiverComp<Integer, Integer> sut = new SenderReceiverCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100).setName("sut").build();
    PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<Integer>> port_spOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_spOut);
    
    ServicePrimitive<Integer> sp1 = new ServicePrimitive<>();
    sp1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(sp1));
    sut.runToCompletion();

    PDU<Integer> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.SYNACK;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp2 = new ServicePrimitive<>();
    sp2.spType = SpType.DT_REQ;
    sp2.data = Optional.of(1);
    sut.port_command().receive(Message.of(sp2));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp3 = new ServicePrimitive<>();
    sp3.spType = SpType.DT_REQ;
    sp3.data = Optional.of(2);
    sut.port_command().receive(Message.of(sp3));
    sut.runToCompletion();

    for (int i = 0; i < 4; i++) {
      PDU<Integer> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(2);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.runToCompletion();
    }

    List<PDU<Integer>> observedPduOut = port_pduOut.getObservedValues();
    assertEquals(5, observedPduOut.size());
    assertEquals(2, observedPduOut.get(3).seq.get());
    assertEquals(2, observedPduOut.get(4).seq.get());
  }

  @Test
  public void testSenderReceiverSlowStart(){
    SenderReceiverCompImpl<Integer, Integer> sut = (SenderReceiverCompImpl) new SenderReceiverCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100).setName("sut").build();
    PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<Integer>> port_spOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_spOut);
    
    ServicePrimitive<Integer> sp1 = new ServicePrimitive<>();
    sp1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(sp1));
    sut.runToCompletion();

    PDU<Integer> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.SYNACK;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    for (int i = 1; i < 7; i++) {
      ServicePrimitive<Integer> sp = new ServicePrimitive<>();
      sp.spType = SpType.DT_REQ;
      sp.data = Optional.of(i);
      sut.port_command().receive(Message.of(sp));
      sut.runToCompletion();
      PDU<Integer> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(i + 1);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.runToCompletion();
    }
    
    assertEquals(64, sut.field_cwnd);
  }

  @Test
  public void testSenderReceiverCongestionAvoidance() {
    SenderReceiverCompImpl<Integer, Integer> sut = (SenderReceiverCompImpl) new SenderReceiverCompBuilder().set_param_initSsthresh(64).set_param_rwnd(100).setName("sut").build();
    PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<Integer>> port_spOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_spOut);
    
    ServicePrimitive<Integer> sp1 = new ServicePrimitive<>();
    sp1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(sp1));
    sut.runToCompletion();

    PDU<Integer> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.SYNACK;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    for (int i = 1; i < 8; i++) {
      ServicePrimitive<Integer> sp = new ServicePrimitive<>();
      sp.spType = SpType.DT_REQ;
      sp.data = Optional.of(i);
      sut.port_command().receive(Message.of(sp));
      sut.runToCompletion();
      PDU<Integer> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(i + 1);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.runToCompletion();
    }
    
    assertEquals(65, sut.field_cwnd);
  }

  @Test
  public void testSenderReceiverFastRecovery() {
    SenderReceiverCompImpl<Integer, Integer> sut = (SenderReceiverCompImpl) new SenderReceiverCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100).setName("sut").build();
    PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<Integer>> port_spOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_spOut);
    
    ServicePrimitive<Integer> sp1 = new ServicePrimitive<>();
    sp1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(sp1));
    sut.runToCompletion();

    PDU<Integer> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.SYNACK;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp2 = new ServicePrimitive<>();
    sp2.spType = SpType.DT_REQ;
    sp2.data = Optional.of(1);
    sut.port_command().receive(Message.of(sp2));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp3 = new ServicePrimitive<>();
    sp3.spType = SpType.DT_REQ;
    sp3.data = Optional.of(2);
    sut.port_command().receive(Message.of(sp3));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp4 = new ServicePrimitive<>();
    sp4.spType = SpType.DT_REQ;
    sp4.data = Optional.of(3);
    sut.port_command().receive(Message.of(sp4));
    sut.runToCompletion();

    // Receive 6 duplicate ACKs
    // Expect cwnd to be 8 -> 2(ssthresh) + 3(per definition) + 3(further DUPACKs)
    for (int i = 0; i < 7; i++) {
      PDU<Integer> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(2);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.runToCompletion();
    }

    // Receive new ACK. Test whether Fast Recovery is exited
    PDU<Integer> pdu = new PDU<>();
    pdu.pduType = PDUType.ACK;
    pdu.seq = Optional.of(3);
    sut.port_pduIn().receive(Message.of(pdu));
    sut.runToCompletion();

    List<PDU<Integer>> observedPduOut = port_pduOut.getObservedValues();
    assertEquals(6, observedPduOut.size());
    assertEquals(2, observedPduOut.get(3).seq.get());
    assertEquals(2, observedPduOut.get(4).seq.get());
    assertEquals(9, sut.field_cwnd);
  }
}
