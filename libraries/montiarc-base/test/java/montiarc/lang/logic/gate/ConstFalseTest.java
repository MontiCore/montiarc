/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConstFalseTest {

  @Test
  public void testConstFalse() {
    // Create a new ConstTrue object
    ConstFalseComp sut = new ConstFalseCompBuilder().setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);
    
    sut.run(2);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(false, observedResults.get(0));
    assertEquals(false, observedResults.get(1));
  }

  @Test
  public void testConstFalseWithDelay() {
    // Create a new ConstTrue object
    // The Component sends a message every 3 ticks(with 2 ticks delay)
    ConstFalseComp sut = new ConstFalseCompBuilder().set_param_delay(2).setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);
    sut.run(6);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(2, observedResults.size());
    assertEquals(false, observedResults.get(0));
    assertEquals(false, observedResults.get(1));
  }

  @Test
  public void testInvalidDelay() {
    // Create a new ConstTrue object
    // The Delay is set as negative to test robustness
    ConstFalseComp sut = new ConstFalseCompBuilder().set_param_delay(-1).setName("sut").build();
    PortObserver<Boolean> resultObserver = new PortObserver<>();
    sut.port_q().connect(resultObserver);

    sut.run(100);
    
    List<Boolean> observedResults = resultObserver.getObservedValues();
    assertEquals(0, observedResults.size());
  }
}
