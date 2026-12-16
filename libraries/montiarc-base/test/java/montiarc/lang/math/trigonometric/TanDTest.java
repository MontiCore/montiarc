/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TanDTest {

  /*
    * Test cases for the TanD component.
    * The test cases cover a range of angles in degrees
    * and their expected tangent values.
    * The expected values are calculated using Math.tan(Math.toRadians(degrees)).
    * Note: The expected values may vary slightly due to floating-point precision.
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 0.0",
      "45.0, 0.9999999999999999",
      "90.0, 1.633123935319537E16",
      "135.0, -1.0000000000000002",
      "180.0, -1.2246467991473532E-16",
      "225.0, 0.9999999999999997",
      "270.0, 5.443746451065123E15",
      "315.0, -1.0000000000000004",
      "360.0, -2.4492935982947064E-16",
      "85.2, 11.908682389101083"
  })
  public void testTanD(double degrees, double expectedResult) {
    TanDComp sut = new TanDCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);

    sut.port_degrees().receive(Message.of(degrees));
    sut.port_degrees().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
    System.out.println(Math.tan(Math.toRadians(90)));
  }
}
