/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConstTrueTest {

  @Test
  public void testConstTrue() {
    // Create a new ConstTrue object
    ConstTrueComp sut = new ConstTrueCompBuilder().setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);
    
    sut.run(2);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(true, observedResults.get(0));
    assertEquals(true, observedResults.get(1));
  }

  @Test
  public void testConstTrueWithDelay() {
    // Create a new ConstTrue object
    // The Component sends a message every 3 ticks(with 2 ticks delay)
    ConstTrueComp sut = new ConstTrueCompBuilder().set_param_delay(2).setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);

    sut.run(6);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(true, observedResults.get(0));
    assertEquals(true, observedResults.get(1));
  }

  @Test
  public void testInvalidDelay() {
    // Create a new ConstTrue object
    // The Delay is set as negative to test robustness
    ConstTrueComp sut = new ConstTrueCompBuilder().set_param_delay(-1).setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);

    sut.run(100);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(0, observedResults.size());
  }
}
