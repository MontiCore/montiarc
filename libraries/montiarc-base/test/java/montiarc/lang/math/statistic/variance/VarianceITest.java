/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import org.junit.jupiter.api.Test;
import montiarc.rte.port.PortObserver;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VarianceITest {

  @Test
  public void testVarianceI() {
    VarianceIComp sut = new VarianceICompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Integer> input1 = new ArrayList<>();
    input1 = List.of(2, 3, 7, 5, 3);
    List<Integer> input2 = new ArrayList<>();
    input2 = List.of(18, 24, 22, 18, 22, 25, 19, 20);
    sut.port_inputList().receive(Message.of(input1));
    sut.port_inputList().receive(Tick.get());
    sut.port_inputList().receive(Message.of(input2));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    List<Double> observedResults = port_result.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(4, observedResults.get(0));
    assertEquals(7.142857142857143, observedResults.get(1));
  }
}
