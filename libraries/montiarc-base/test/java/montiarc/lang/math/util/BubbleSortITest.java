/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BubbleSortITest {

  @Test
  public void testBubbleSortI() {
    BubbleSortIComp sut = new BubbleSortICompBuilder().setName("sut").build();
    PortObserver<List<Integer>> port_result = new PortObserver<>();
    sut.port_sortedList().connect(port_result);
    
    List<Integer> input = new ArrayList<>();
    input = List.of(9,8,7,3,4,5,9124,12);
    sut.port_unsortedList().receive(Message.of(input));
    sut.port_unsortedList().receive(Tick.get());
    sut.runToCompletion();
    
    List<List<Integer>> observedLists = port_result.getObservedValues();
    assertEquals(1, observedLists.size());
    assertEquals(8, observedLists.get(0).size());
    assertEquals(List.of(3, 4, 5, 7, 8, 9, 12, 9124), observedLists.get(0));
  }
}
