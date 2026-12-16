/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BubbleSortLTest {

  @Test
  public void testBubbleSortL() {
    BubbleSortLComp sut = new BubbleSortLCompBuilder().setName("sut").build();
    PortObserver<List<Long>> port_result = new PortObserver<>();
    sut.port_sortedList().connect(port_result);
    
    List<Long> input = new ArrayList<>();
    input = List.of((long)9,(long)8,(long)7,(long)3,(long)4,(long)5,(long)9124,(long)12);
    sut.port_unsortedList().receive(Message.of(input));
    sut.port_unsortedList().receive(Tick.get());
    sut.runToCompletion();
    
    List<List<Long>> observedStorageList = port_result.getObservedValues();
    assertEquals(1, observedStorageList.size());
    assertEquals(8, observedStorageList.get(0).size());
    assertEquals(List.of((long)3, (long)4, (long)5, (long)7, (long)8, (long)9, (long)12, (long)9124), observedStorageList.get(0));
  }
}
