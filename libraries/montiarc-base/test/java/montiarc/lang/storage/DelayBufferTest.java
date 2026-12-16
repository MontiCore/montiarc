/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DelayBufferTest {

  @Test
  public void testDelayBuffer() {
    DelayBufferComp sut = new DelayBufferCompBuilder().set_param_delay(2).set_param_bufferSize(10).setName("sut").build();
    PortObserver<Integer> port_output = new PortObserver<>();
    sut.port_o().connect(port_output);

    sut.port_i().receive(Message.of(1));
    sut.port_i().receive(Message.of(2));
    sut.run(1);

    assertEquals(0, port_output.getObservedValues().size());
  }

  @Test
  public void testDropsMessagesWhenFull() {
    DelayBufferComp<Integer> sut = new DelayBufferCompBuilder<Integer>().set_param_delay(1).set_param_bufferSize(2).setName("sut").build();
    PortObserver<Integer> port_output = new PortObserver<>();
    sut.port_o().connect(port_output);

    sut.port_i().receive(Message.of(1));
    sut.port_i().receive(Message.of(2));
    sut.port_i().receive(Message.of(3));
    sut.run(5);
    assertEquals(List.of(1, 2), port_output.getObservedValues());

    // There is space again once the messages have left the buffer
    sut.port_i().receive(Message.of(4));
    sut.run(5);
    assertEquals(List.of(1, 2, 4), port_output.getObservedValues());
  }
}
