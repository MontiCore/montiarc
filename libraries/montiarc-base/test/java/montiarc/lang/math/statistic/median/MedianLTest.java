/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.median;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MedianLTest {

  @Test
  public void testMedianL() {
    MedianLComp sut = new MedianLCompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    List<Long> input1 = new ArrayList<>();
    input1 = List.of((long)1,(long)2,(long)3,(long)4,(long)5,(long)6,(long)7,(long)8);
    List<Long> input2 = new ArrayList<>();
    input2 = List.of((long)1,(long)8,(long)3,(long)4,(long)5,(long)7,(long)6,(long)2,(long)9);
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
