/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.ip;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MediumIPTest {

  @Test
  public void testMediumWithLoss(){
    MediumIPComp<Integer, Integer> sut = new MediumIPCompBuilder().set_param_lossrate(100)
        .set_param_capacityChannel1(3)
        .set_param_capacityChannel2(3)
        .set_param_latencyChannel1(1)
        .set_param_latencyChannel2(1).setName("sut").build();
    PortObserver<Integer> directionAObserver = new PortObserver<>();
    sut.port_outputA().connect(directionAObserver);
    
    for(int i = 0; i < 10; i++){
      sut.port_inputA().receive(Message.of(i));
    }
    sut.run(20);

    List<Integer> observedValues = directionAObserver.getObservedValues();
    assertEquals(0, observedValues.size());
  }

  @Test
  public void testMediumWithoutLoss(){
    MediumIPComp<Integer, Integer> sut = new MediumIPCompBuilder().set_param_lossrate(0)
        .set_param_capacityChannel1(10)
        .set_param_capacityChannel2(10)
        .set_param_latencyChannel1(3)
        .set_param_latencyChannel2(3).setName("sut").build();
    PortObserver<Integer> directionAObserver = new PortObserver<>();
    sut.port_outputA().connect(directionAObserver);
    
    for(int i = 0; i < 20; i++){
      sut.port_inputA().receive(Message.of(i));
    }
    sut.run(50);

    List<Integer> observedValues = directionAObserver.getObservedValues();
    assertTrue(observedValues.size() > 0);
  }

  @Test
  public void testBothChannelsAreUsedDespiteLoss(){
    // Messages of channel 2 do not arrive within the test, hence all observed messages used channel 1
    assertTrue(countMessagesOfFastChannel(0, 1000) > 0);
    // And vice versa
    assertTrue(countMessagesOfFastChannel(1000, 0) > 0);
  }

  private int countMessagesOfFastChannel(int latencyChannel1, int latencyChannel2) {
    MediumIPComp<Integer, Integer> sut = new MediumIPCompBuilder().set_param_lossrate(60)
        .set_param_capacityChannel1(500)
        .set_param_capacityChannel2(500)
        .set_param_latencyChannel1(latencyChannel1)
        .set_param_latencyChannel2(latencyChannel2).setName("sut").build();
    PortObserver<Integer> directionAObserver = new PortObserver<>();
    sut.port_outputA().connect(directionAObserver);

    for(int i = 0; i < 500; i++){
      sut.port_inputA().receive(Message.of(i));
    }
    sut.run(20);

    return directionAObserver.getObservedValues().size();
  }
}
