/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class LogTenTest {

  @Test
  public void testLogTen() {
    LogTenComp sut = new LogTenCompBuilder().setName("sut").build();
    PortObserver<Double> result = new PortObserver<>();
    PortObserver<Boolean> invalidInput = new PortObserver<>();
    sut.port_r().connect(result);
    sut.port_invalidInput().connect(invalidInput);

    for (double number : new double[]{1000, 0, -1, 1}) {
      sut.port_a().receive(Message.of(number));
      sut.port_a().receive(Tick.get());
    }
    sut.runToCompletion();

    Assertions.assertEquals(List.of(3.0, 0.0), result.getObservedValues());
    Assertions.assertEquals(List.of(false, true, true, false), invalidInput.getObservedValues());
  }
}
