/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

public class LogTest {

  @ParameterizedTest
  @CsvSource({"8, 2, 3", "100, 10, 2", "1, 5, 0", "8, 0.5, -3"})
  public void testValidInput(double number, double base, double expected) {
    PortObserver<Double> result = new PortObserver<>();
    PortObserver<Boolean> invalidInput = new PortObserver<>();
    run(number, base, result, invalidInput);

    Assertions.assertEquals(1, result.getObservedValues().size());
    Assertions.assertEquals(expected, result.getObservedValues().get(0), 1e-9);
    Assertions.assertEquals(List.of(false), invalidInput.getObservedValues());
  }

  @ParameterizedTest
  @CsvSource({"0, 10", "-1, 10", "8, 1", "8, 0", "8, -2"})
  public void testInvalidInput(double number, double base) {
    PortObserver<Double> result = new PortObserver<>();
    PortObserver<Boolean> invalidInput = new PortObserver<>();
    run(number, base, result, invalidInput);

    Assertions.assertEquals(List.of(), result.getObservedValues());
    Assertions.assertEquals(List.of(true), invalidInput.getObservedValues());
  }

  private void run(double number, double base, PortObserver<Double> result, PortObserver<Boolean> invalidInput) {
    LogComp sut = new LogCompBuilder().setName("sut").build();
    sut.port_r().connect(result);
    sut.port_invalidInput().connect(invalidInput);

    sut.port_a().receive(Message.of(number));
    sut.port_base().receive(Message.of(base));
    sut.port_a().receive(Tick.get());
    sut.port_base().receive(Tick.get());
    sut.runToCompletion();
  }
}
