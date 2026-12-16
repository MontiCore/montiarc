/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.median;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MedianITest {

  @Test
  public void testMedianI() {
    MedianIComp sut = new MedianICompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Integer> input1 = new ArrayList<>();
    input1 = List.of(1,2,3,4,5,6,7,8);
    List<Integer> input2 = new ArrayList<>();
    input2 = List.of(1,8,3,4,5,7,6,2,9);
    sut.port_inputList().receive(Message.of(input1));
    sut.port_inputList().receive(Tick.get());
    sut.port_inputList().receive(Message.of(input2));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    List<Double> observedResults = port_result.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(4.5, observedResults.get(0));
    assertEquals(5, observedResults.get(1));
  }
}
