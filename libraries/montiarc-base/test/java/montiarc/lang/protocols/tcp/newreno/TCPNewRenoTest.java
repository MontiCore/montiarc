/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TCPNewRenoTest {

  @Test
  public void testTCPNewReno() {
    TCPNewRenoComp<Integer, String> sut = new TCPNewRenoCompBuilder()
        .setName("sut").set_param_lossrate(0).set_param_initSsthresh(100).set_param_rtt(15).set_param_rwndA(100)
        .set_param_rwndB(100).set_param_latencyChannel1(0).set_param_latencyChannel2(0).set_param_capacityChannel1(10)
        .set_param_capacityChannel2(10).build();
    PortObserver<String> componentAObserver = new PortObserver<>();
    PortObserver<Integer> componentBObserver = new PortObserver<>();
    sut.port_outputA().connect(componentAObserver);
    sut.port_outputB().connect(componentBObserver);
   
    for (int i = 0; i < 10; i++) {
      sut.port_inputA().receive(Message.of(i));
    }
    for (int i = 0; i < 10; i++) {
      sut.port_inputB().receive(Message.of("String " + i));
    }
    sut.run(500);

    List<String> observedValuesA = componentAObserver.getObservedValues();
    List<Integer> observedValuesB = componentBObserver.getObservedValues();
    assertEquals(10, observedValuesA.size());
    assertEquals(10, observedValuesB.size());
  }
}
