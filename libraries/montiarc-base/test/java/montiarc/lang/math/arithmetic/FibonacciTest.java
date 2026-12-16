/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FibonacciTest {

  @ParameterizedTest
  @CsvSource({
    "0, 0",
    "1, 1",
    "2, 1",
    "3, 2",
    "4, 3",
    "5, 5",
    "6, 8",
    "7, 13",
    "8, 21",
    "9, 34",
    "10, 55"
  })
  public void testFibonacci(int index, int expectedFibNumber) {
    FibonacciComp sut = new FibonacciCompBuilder().setName("sut").build();
    PortObserver<Integer> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);
    
    sut.port_n().receive(Message.of(index));
    sut.port_n().receive(Tick.get());
    sut.runToCompletion();

    List<Integer> observedResults = port_result.getObservedValues();
    assertEquals(expectedFibNumber, observedResults.get(0));
  }
}
