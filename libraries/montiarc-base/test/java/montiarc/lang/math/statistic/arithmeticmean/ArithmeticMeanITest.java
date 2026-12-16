/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.arithmeticmean;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArithmeticMeanITest {

  @Test
  public void testArithmeticMeanI() {
    ArithmeticMeanIComp sut = new ArithmeticMeanICompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Integer> input = new ArrayList<>();
    input = List.of(1,2,3,4,5,6,7,8);
    sut.port_inputList().receive(Message.of(input));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    List<Double> observedResults = port_result.getObservedValues();
    assertEquals(1, observedResults.size());
    assertEquals(4.5, observedResults.get(0));
  }
}
