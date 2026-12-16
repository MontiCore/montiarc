/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ToggleTriggerTest {
  
  @Test
  public void testToggleTrigger(){
    ToggleTriggerComp sut = new ToggleTriggerCompBuilder().set_param_maxDelay(1).setName("sut").build();
    PortObserver<Boolean> port_triggerEvent = new PortObserver<>();
    sut.port_triggerEvent().connect(port_triggerEvent);

    sut.port_controlState().receive(Message.of(true));
    sut.port_controlState().receive(Tick.get());
    sut.port_tickSignal().receive(Message.of(true));
    sut.port_tickSignal().receive(Tick.get());
    sut.port_controlState().receive(Tick.get());
    sut.port_tickSignal().receive(Message.of(true));
    sut.port_tickSignal().receive(Tick.get());
    
    sut.runToCompletion();
    
    List<Boolean> observedStorageList = port_triggerEvent.getObservedValues();
    assertEquals(1, observedStorageList.size());
  }
}
