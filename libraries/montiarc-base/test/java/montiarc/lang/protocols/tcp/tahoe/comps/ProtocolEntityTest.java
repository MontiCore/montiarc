/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.tahoe.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.ServicePrimitive;
import montiarc.lang.protocols.tcp.SpType;
import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProtocolEntityTest {

  @Test
  public void testProtocolEntityTimeout() {
    ProtocolEntityComp<String, String> sut = new ProtocolEntityCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100).set_param_rtt(15).setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    
    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_REQ;
    sut.port_command().receive(Message.of(servicePrimitive1));
    sut.run(17);

    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    assertEquals(2, observedPduOut.size());
  }
}
