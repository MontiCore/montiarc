/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.arithmeticmean;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArithmeticMeanDTest {

  @Test
  public void testArithmeticMeanD() {
    ArithmeticMeanDComp sut = new ArithmeticMeanDCompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Double> input = new ArrayList<>();
    input = List.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0);
    sut.port_inputList().receive(Message.of(input));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    List<Double> observedResults = port_result.getObservedValues();
    assertEquals(1, observedResults.size());
    assertEquals(4.5, observedResults.get(0));
  }
}
