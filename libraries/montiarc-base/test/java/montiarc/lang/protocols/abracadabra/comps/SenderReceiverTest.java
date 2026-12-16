/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.PDUType;
import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.protocols.abracadabra.SpType;
import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SenderReceiverTest {

  @Test
  public void testSenderReceiver() {
    SenderReceiverComp<String, String> sut = new SenderReceiverCompBuilder().setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> port_response = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_response);

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(servicePrimitive1));
    sut.runToCompletion();

    PDU<String> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.CONNECTIONCONFIRMATION;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive2 = new ServicePrimitive<>();
    servicePrimitive2.spType = SpType.DT_REQ;
    servicePrimitive2.data = Optional.of("Sting1");
    sut.port_command().receive(Message.of(servicePrimitive2));
    ServicePrimitive<String> servicePrimitive3 = new ServicePrimitive<>();
    servicePrimitive3.spType = SpType.DT_REQ;
    servicePrimitive3.data = Optional.of("Sting2");
    sut.port_command().receive(Message.of(servicePrimitive3));
    sut.runToCompletion();

    PDU<String> pdu2 = new PDU<>();
    pdu2.pduType = PDUType.ACKNOWLEDGEMENT;
    pdu2.seq = Optional.of(true);
    sut.port_pduIn().receive(Message.of(pdu2));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive4 = new ServicePrimitive<>();
    servicePrimitive4.spType = SpType.DT_REQ;
    servicePrimitive4.data = Optional.of("Sting3");
    sut.port_command().receive(Message.of(servicePrimitive4));
    sut.runToCompletion();

    PDU<String> pdu3 = new PDU<>();
    pdu3.pduType = PDUType.DISCONNECTIONREQUEST;
    sut.port_pduIn().receive(Message.of(pdu3));
    sut.runToCompletion();
    
    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    List<ServicePrimitive<String>> observedResponse = port_response.getObservedValues();
    assertEquals(4, observedPduOut.size());
    assertEquals(2, observedResponse.size());
  }
  
  @Test
  public void testRetransmissionConnectionEstablishment(){
    SenderReceiverComp<String, String> sut = new SenderReceiverCompBuilder().set_param_maxRetransmissionTimes(3).setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> port_response = new PortObserver<>();
    PortObserver<Boolean> port_startTimerSignal = new PortObserver<>();
    sut.port_startTimerSignal().connect(port_startTimerSignal);
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_response);

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(servicePrimitive1));
    sut.runToCompletion();

    for(int i = 0; i < 5; i++){
      sut.port_timerSignal().receive(Message.of(true));
      sut.runToCompletion();
    }

    sut.runToCompletion();
    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    List<ServicePrimitive<String>> observedResponse = port_response.getObservedValues();
    List<Boolean> observedStartTimerSignal = port_startTimerSignal.getObservedValues();
    assertEquals(5, observedPduOut.size());
    assertEquals(PDUType.CONNECTIONREQUEST, observedPduOut.get(0).pduType);
    assertEquals(PDUType.CONNECTIONREQUEST, observedPduOut.get(1).pduType);
    assertEquals(PDUType.CONNECTIONREQUEST, observedPduOut.get(2).pduType);
    assertEquals(PDUType.CONNECTIONREQUEST, observedPduOut.get(3).pduType);
    assertEquals(PDUType.DISCONNECTIONREQUEST, observedPduOut.get(4).pduType);
  }

  @Test
  public void testRetransmissionDataTransfer(){
    SenderReceiverComp<String, String> sut = new SenderReceiverCompBuilder().set_param_maxRetransmissionTimes(3).setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> port_response = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    sut.port_response().connect(port_response);

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(servicePrimitive1));
    sut.runToCompletion();

    PDU<String> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.CONNECTIONCONFIRMATION;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive2 = new ServicePrimitive<>();
    servicePrimitive2.spType = SpType.DT_REQ;
    servicePrimitive2.data = Optional.of("Sting1");
    sut.port_command().receive(Message.of(servicePrimitive2));
    sut.runToCompletion();

    for(int i = 0; i < 5; i++){
      sut.port_timerSignal().receive(Message.of(true));
      sut.runToCompletion();
    }

    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    assertEquals(6, observedPduOut.size());
    assertEquals(PDUType.CONNECTIONREQUEST, observedPduOut.get(0).pduType);
    assertEquals(PDUType.DATATRANSFER, observedPduOut.get(1).pduType);
    assertEquals(PDUType.DATATRANSFER, observedPduOut.get(2).pduType);
    assertEquals(PDUType.DATATRANSFER, observedPduOut.get(3).pduType);
    assertEquals(PDUType.DATATRANSFER, observedPduOut.get(4).pduType);
    assertEquals(PDUType.DISCONNECTIONREQUEST, observedPduOut.get(5).pduType);
  }
}
