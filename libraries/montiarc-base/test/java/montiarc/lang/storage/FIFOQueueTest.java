/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FIFOQueueTest {

  @Test
  public void testFIFOQueue() {
    // Create a new FIFOQueue object
    FIFOQueueCompImpl<String> sut = (FIFOQueueCompImpl) new FIFOQueueCompBuilder().set_param_capacity(2).setName("sut").build();
    PortObserver<String> dequeuedObserver = new PortObserver<>();
    PortObserver<Boolean> isEmptyObserver = new PortObserver<>();
    PortObserver<Boolean> isFullObserver = new PortObserver<>();
    sut.port_dequeued().connect(dequeuedObserver);
    sut.port_isEmpty().connect(isEmptyObserver);
    sut.port_isFull().connect(isFullObserver);

    // Enqueue some messages
    sut.port_enqueue().receive(Message.of("String1"));
    sut.port_enqueue().receive(Message.of("String2"));
    sut.port_enqueue().receive(Message.of("String3"));
    sut.runToCompletion();

    // Dequeue messages
    sut.port_doDequeue().receive(Message.of(true));
    sut.runToCompletion();

    // Check the observed values
    List<String> dequeuedValues = dequeuedObserver.getObservedValues();
    List<Boolean> isEmptyValues = isEmptyObserver.getObservedValues();
    List<Boolean> isFullValues = isFullObserver.getObservedValues();
    assertTrue(dequeuedValues.size() == 1);
    assertTrue(isEmptyValues.size() == 0);
    assertTrue(isFullValues.size() == 1);
    assertEquals("String1", dequeuedValues.get(0));
    assertEquals("String2", sut.field_data.get(0));
    assertEquals(1, sut.field_data.size());
  }
}
