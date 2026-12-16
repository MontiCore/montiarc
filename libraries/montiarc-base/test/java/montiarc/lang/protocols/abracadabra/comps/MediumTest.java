/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MediumTest {

  @Test
  public void testMediumWithLoss(){
    MediumComp<Integer, Integer> sut = new MediumCompBuilder().set_param_lossrate(100).setName("sut").build();
    PortObserver<Integer> directionAObserver = new PortObserver<>();
    sut.port_outputA().connect(directionAObserver);

    for(int i = 0; i < 10; i++){
      sut.port_inputA().receive(Message.of(i));
    }
    sut.runToCompletion();

    List<Integer> observedValues = directionAObserver.getObservedValues();
    assertEquals(0, observedValues.size());
  }

  @Test
  public void testMediumWithoutLoss(){
    MediumComp<Integer, Integer> sut = new MediumCompBuilder().set_param_lossrate(0).setName("sut").build();
    PortObserver<Integer> directionAObserver = new PortObserver<>();
    sut.port_outputA().connect(directionAObserver);

    for(int i = 0; i < 10; i++){
      sut.port_inputA().receive(Message.of(i));
    }
    sut.runToCompletion();

    List<Integer> observedValues = directionAObserver.getObservedValues();
    assertEquals(10, observedValues.size());
  }
}
