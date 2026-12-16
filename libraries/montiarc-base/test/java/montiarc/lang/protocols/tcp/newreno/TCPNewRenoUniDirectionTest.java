/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TCPNewRenoUniDirectionTest {

  @Test
  public void testTCPNewReno() {
    TCPNewRenoUniDirectionComp<Integer> sut = new TCPNewRenoUniDirectionCompBuilder()
        .setName("sut").set_param_lossrate(0).set_param_initSsthresh(100).set_param_rtt(15).set_param_rwndA(100)
        .set_param_rwndB(100).set_param_latencyChannel1(0).set_param_latencyChannel2(0).set_param_capacityChannel1(10)
        .set_param_capacityChannel2(10).build();
    PortObserver<Integer> componentBObserver = new PortObserver<>();
    sut.port_output().connect(componentBObserver);
    
    for (int i = 0; i < 10; i++) {
      sut.port_input().receive(Message.of(i));
    }
    sut.run(500);

    List<Integer> observedValuesB = componentBObserver.getObservedValues();
    assertEquals(10, observedValuesB.size());
  }
}
