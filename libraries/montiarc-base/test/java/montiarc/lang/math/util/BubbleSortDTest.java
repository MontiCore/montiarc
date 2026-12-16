/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BubbleSortDTest {

  @Test
  public void testBubbleSortD() {
    BubbleSortDComp sut = new BubbleSortDCompBuilder().setName("sut").build();
    PortObserver<List<Double>> port_result = new PortObserver<>();
    sut.port_sortedList().connect(port_result);
    
    List<Double> input = new ArrayList<>();
    input = List.of(9.0,8.0,7.0,3.0,4.0,5.0,9124.0,12.0);
    sut.port_unsortedList().receive(Message.of(input));
    sut.port_unsortedList().receive(Tick.get());
    sut.runToCompletion();
    
    List<List<Double>> observedLists = port_result.getObservedValues();
    assertEquals(1, observedLists.size());
    assertEquals(8, observedLists.get(0).size());
    assertEquals(List.of(3.0, 4.0, 5.0, 7.0, 8.0, 9.0, 12.0, 9124.0), observedLists.get(0));
  }
}
