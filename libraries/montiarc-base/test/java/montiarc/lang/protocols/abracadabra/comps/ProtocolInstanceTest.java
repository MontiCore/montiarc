/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.PDUType;
import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProtocolInstanceTest {

  @Test
  public void testProtocolInstance() {
    ProtocolInstanceComp<Integer, Integer> sut = new ProtocolInstanceCompBuilder().set_param_maxDelay(2).set_param_maxRetransmissionTimes(2).setName("sut").build();
    PortObserver<PDU<Integer>> port_pduOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);

    sut.port_dataToSend().receive(Message.of(1));
    for(int i = 0; i < 20; i++){
      sut.port_dataToSend().receive(Tick.get());
      sut.port_disconnect().receive(Tick.get());
      sut.port_pduIn().receive(Tick.get());
    }
    sut.run(30);

    assertEquals(4, port_pduOut.getObservedValues().size());
    // Init request
    assertEquals(PDUType.CONNECTIONREQUEST, port_pduOut.getObservedValues().get(0).pduType);
    // Retransmission request
    assertEquals(PDUType.CONNECTIONREQUEST, port_pduOut.getObservedValues().get(1).pduType);
    assertEquals(PDUType.CONNECTIONREQUEST, port_pduOut.getObservedValues().get(2).pduType);
    // Disconnect request
    assertEquals(PDUType.DISCONNECTIONREQUEST, port_pduOut.getObservedValues().get(3).pduType);
    
  }
}
