/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TanRTest {

  /*
    * Test cases for the TanR component.
    * The test cases cover a range of angles in radians
    * and their expected tangent values.
    * The expected values are calculated using Math.tan(radians).
    * Note: The expected values are approximate due to floating-point precision.
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 0.0",
      "0.7853981633974483, 0.9999999999999999",
      "1.5707963267948966, 1.633123935319537E16",
      "2.356194490192345, -1.0000000000000002",
      "3.141592653589793, -1.2246467991473532E-16",
      "3.9269908169872414, 0.9999999999999997",
      "4.71238898038469, 5.443746451065123E15",
      "5.497787143782138, -1.0000000000000004",
      "6.283185307179586, -2.4492935982947064E-16",
      "1.4870205226991688, 11.908682389101083"
  })
  public void testTanR(double radians, double expectedResult) {
    TanRComp sut = new TanRCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);

    sut.port_radians().receive(Message.of(radians));
    sut.port_radians().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
  }
}
