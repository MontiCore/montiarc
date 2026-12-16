/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AbracadabraProtocolUniDirectionTest {

  @Test
  public void testAbracadabraProtocol() {
    AbracadabraProtocolUniDirectionComp<Integer> sut = new AbracadabraProtocolUniDirectionCompBuilder()
        .setName("sut").set_param_lossrate(0).set_param_maxDelayA(5).set_param_maxRetransmissionTimesA(2)
        .build();
    PortObserver<Integer> componentBObserver = new PortObserver<>();
    sut.port_output().connect(componentBObserver);
    
    for (int i = 0; i < 10; i++) {
      sut.port_input().receive(Message.of(i));
    }
    sut.run(50);

    List<Integer> observedValuesB = componentBObserver.getObservedValues();
    assertEquals(10, observedValuesB.size());
  }
}
