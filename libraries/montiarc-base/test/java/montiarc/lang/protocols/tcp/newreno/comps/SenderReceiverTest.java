/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.PDUType;
import montiarc.lang.protocols.tcp.ServicePrimitive;
import montiarc.lang.protocols.tcp.SpType;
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

    PDU<Integer> pdu2 = new PDU<>();
    pdu2.pduType = PDUType.ACK;
    pdu2.seq = Optional.of(2);
    sut.port_pduIn().receive(Message.of(pdu2));
    sut.runToCompletion();

    ServicePrimitive<Integer> sp3 = new ServicePrimitive<>();
    sp3.spType = SpType.DT_REQ;
    sp3.data = Optional.of(2);
    sut.port_command().receive(Message.of(sp3));
    sut.runToCompletion();

    PDU<Integer> pdu3 = new PDU<>();
    pdu3.pduType = PDUType.ACK;
    pdu3.seq = Optional.of(3);
    sut.port_pduIn().receive(Message.of(pdu3));
    sut.runToCompletion();

    for(int i = 0; i < 5; i++) {
      ServicePrimitive<Integer> sp = new ServicePrimitive<>();
      sp.spType = SpType.DT_REQ;
      sp.data = Optional.of(i+3);
      sut.port_command().receive(Message.of(sp));
      sut.runToCompletion();
    }
    for (int i = 0; i < 5; i++) {
      PDU<Integer> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(4);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.runToCompletion();
    }
    PDU<Integer> pdu4 = new PDU<>();
    pdu4.pduType = PDUType.ACK;
    pdu4.seq = Optional.of(5);
    sut.port_pduIn().receive(Message.of(pdu4));
    sut.runToCompletion();

    PDU<Integer> pdu5 = new PDU<>();
    pdu5.pduType = PDUType.ACK;
    pdu5.seq = Optional.of(6);
    sut.port_pduIn().receive(Message.of(pdu5));
    sut.runToCompletion();

    List<PDU<Integer>> observedPduOut = port_pduOut.getObservedValues();
    assertEquals(12, observedPduOut.size());
    assertEquals(4, observedPduOut.get(9).seq.get());
    assertEquals(5, observedPduOut.get(10).seq.get());
    assertEquals(6, observedPduOut.get(11).seq.get());
  }
}
