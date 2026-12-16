/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SinDTest {

  /*
    * Test cases for the SinD component.
    * The test cases cover a range of angles in degrees
    * and their expected sine values.
    * The expected values are calculated using Math.sin(Math.toRadians(degrees)).
    * Note: The expected values are approximate due to floating-point precision.
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 0.0",
      "45.0, 0.7071067811865475",
      "90.0, 1.0",
      "135.0, 0.7071067811865476",
      "180.0, 1.2246467991473532E-16",
      "225.0, -0.7071067811865475",
      "270.0, -1.0",
      "315.0, -0.7071067811865477",
      "360.0, -2.4492935982947064E-16",
      "85.2, 0.9964928592495044",
  })
  public void testSinD(double degrees, double expectedResult) {
    SinDComp sut = new SinDCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);
    
    sut.port_degrees().receive(Message.of(degrees));
    sut.port_degrees().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
  }
}
