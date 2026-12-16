/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.comps;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;

public class TimeoutTriggerTest {

  @Test
  public void testTimeoutTrigger() {
    TimeoutTriggerComp sut = new TimeoutTriggerCompBuilder().set_param_rtt(3).setName("sut").build();
    PortObserver<Integer> portObserver_timeout = new PortObserver<>();
    sut.port_timeoutSeq().connect(portObserver_timeout);

    sut.port_sentSeq().receive(Message.of(1));
    sut.run(2);
    assertEquals(0, portObserver_timeout.getObservedValues().size());

    sut.run(2);
    assertEquals(1, portObserver_timeout.getObservedValues().size());
  }
}
