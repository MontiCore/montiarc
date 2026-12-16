/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FactorialTest {

  @Test
  public void testFactorial() {
    FactorialComp sut = new FactorialCompBuilder().setName("sut").build();
    PortObserver<Integer> port_result = new PortObserver<>();
    sut.port_r().connect(port_result);

    sut.port_n().receive(Message.of(5));
    sut.port_n().receive(Tick.get());
    sut.runToCompletion();
    
    List<Integer> observedValues = port_result.getObservedValues();
    assertEquals(120, observedValues.get(0));
  }
}
