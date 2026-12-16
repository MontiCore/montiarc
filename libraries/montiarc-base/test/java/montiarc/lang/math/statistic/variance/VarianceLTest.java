/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VarianceLTest {

  @Test
  public void testVarianceL() {
    VarianceLComp sut = new VarianceLCompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Long> input1 = new ArrayList<>();
    input1 = List.of((long)2, (long)3, (long)7, (long)5, (long)3);
    List<Long> input2 = new ArrayList<>();
    input2 = List.of((long)18, (long)24, (long)22, (long)18, (long)22, (long)25, (long)19, (long)20);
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
