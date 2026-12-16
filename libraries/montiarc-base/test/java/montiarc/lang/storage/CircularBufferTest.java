/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CircularBufferTest {

  @Test
  public void testCircularBuffer() {
    // Create a new CircularBuffer object
    CircularBufferCompImpl<String> sut = (CircularBufferCompImpl) new CircularBufferCompBuilder().set_param_size(2).setName("sut").build();

    // Enqueue some messages
    sut.port_i().receive(Message.of("String1"));
    sut.port_i().receive(Message.of("String2"));
    sut.port_i().receive(Message.of("String3"));
    sut.runToCompletion();
    
    // Check whether the oldest data element is overwritten
    List<String> buffer = sut.field_buffer;
    assertEquals(2, buffer.size());
    assertEquals("String2", buffer.get(0));
    assertEquals("String3", buffer.get(1));
  }
}
