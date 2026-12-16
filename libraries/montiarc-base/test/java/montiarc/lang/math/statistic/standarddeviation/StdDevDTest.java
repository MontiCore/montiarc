/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.standarddeviation;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StdDevDTest {

  @Test
  public void testStdDevD() {
    StdDevDComp sut = new StdDevDCompBuilder().setName("sut").build();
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
    assertEquals(2, observedResults.get(0));
    assertEquals(2.6726124191242437, observedResults.get(1));
  }

  @Test
  public void testNoResultForEmptyList() {
    StdDevDComp sut = new StdDevDCompBuilder().setName("sut").build();
    PortObserver<Double> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    sut.port_inputList().receive(Message.of(new ArrayList<Double>()));
    sut.port_inputList().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(List.of(), port_result.getObservedValues());
  }
}
