/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ImplicationTest {

  @ParameterizedTest
  @CsvSource({
      // A -> B  result
      "true, true, true",
      "true, false, false",
      "false, true, true",
      "false, false, true"
  })
  public void testImplication(boolean antecedent, boolean consequent, boolean result) {
    // sut setup
    ImplicationComp sut = new ImplicationCompBuilder().setName("sut").build();
    PortObserver<Boolean> portObserver_result = new PortObserver<>();
    sut.port_q().connect(portObserver_result);
    // when

    sut.port_a().receive(Message.of(antecedent));
    sut.port_b().receive(Message.of(consequent));
    sut.port_a().receive(Tick.get());
    sut.port_b().receive(Tick.get());
    sut.runToCompletion();
    
    //then
    assertTrue(portObserver_result.getObservedValues().get(0) == result);
  }
}
