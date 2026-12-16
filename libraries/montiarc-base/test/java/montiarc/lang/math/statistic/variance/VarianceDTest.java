/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VarianceDTest {

  @Test
  public void testVarianceD() {
    VarianceDComp sut = new VarianceDCompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Double> input1 = new ArrayList<>();
    input1 = List.of(2.0, 3.0, 7.0, 5.0, 3.0);
    List<Double> input2 = new ArrayList<>();
    input2 = List.of(18.0, 24.0, 22.0, 18.0, 22.0, 25.0, 19.0, 20.0);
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
