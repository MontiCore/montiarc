/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.protocols.abracadabra.SpType;
import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProtocolEntityTest {

  @Test
  public void testProtocolEntityRetransmission() {
    ProtocolEntityComp<String, String> sut = new ProtocolEntityCompBuilder().set_param_maxDelay(5).set_param_maxRetransmissionTimes(3).setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    PortObserver<ServicePrimitive<String>> port_response = new PortObserver<>();
    sut.port_response().connect(port_response);
    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(servicePrimitive1));
    sut.run(1);

    for(int i = 0; i < 30; i++){
      sut.port_command().receive(Tick.get());
      sut.port_pduIn().receive(Tick.get());
      sut.run(1);
    }

    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    List<ServicePrimitive<String>> observedResponse = port_response.getObservedValues();
    assertEquals(5, observedPduOut.size());
    assertEquals(0, observedResponse.size());
  }
}
