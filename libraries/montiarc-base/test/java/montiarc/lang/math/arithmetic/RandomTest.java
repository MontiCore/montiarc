/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class RandomTest {

  @Test
  public void testRandom() {
    RandomComp sut = new RandomCompBuilder().setName("sut").build();
    PortObserver<Double> result = new PortObserver<>();
    sut.port_r().connect(result);

    // Test Invalid
    // If received false, no number should be generated
    sut.port_generate().receive(Message.of(false));
    sut.port_generate().receive(Tick.get());
    // Test Valid
    sut.port_generate().receive(Message.of(true));
    sut.port_generate().receive(Tick.get());
    sut.port_generate().receive(Message.of(true));
    sut.port_generate().receive(Tick.get());
    
    sut.runToCompletion();
    
    List<Double> observedResults = result.getObservedValues();
    
    Assertions.assertTrue(observedResults.size() == 2);
    // generated random number should between 0 and 1
    for(Double observedResult : observedResults){
      Assertions.assertTrue(observedResult > 0);
      Assertions.assertTrue(observedResult < 1);
    }
  }
}
