/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.standarddeviation;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import org.junit.jupiter.api.Test;
import montiarc.rte.port.PortObserver;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StdDevITest {

  @Test
  public void testStdDevI() {
    StdDevIComp sut = new StdDevICompBuilder().setName("sut").build();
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
    assertEquals(2, observedResults.get(0));
    assertEquals(2.6726124191242437, observedResults.get(1));
  }

  @Test
  public void testNoResultForEmptyList() {
    StdDevIComp sut = new StdDevICompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    sut.port_inputList().receive(Message.of(new ArrayList<Integer>()));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(List.of(), port_result.getObservedValues());
  }
}
