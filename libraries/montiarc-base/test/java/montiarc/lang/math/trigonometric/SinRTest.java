/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SinRTest {

  /*
   * Test cases for the SinR component.
   * The test cases cover a range of angles in radians
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 0.0",
      "0.7853981633974483, 0.7071067811865475",
      "1.5707963267948966, 1.0",
      "2.356194490192345, 0.7071067811865476",
      "3.141592653589793, 1.2246467991473532E-16",
      "3.9269908169872414, -0.7071067811865475",
      "4.71238898038469, -1.0",
      "5.497787143782138, -0.7071067811865477",
      "6.283185307179586, -2.4492935982947064E-16",
      "1.4870205226991688, 0.9964928592495044",
  })
  public void testSinR(double radians, double expectedResult) {
    SinRComp sut = new SinRCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);

    sut.port_radians().receive(Message.of(radians));
    sut.port_radians().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
  }
}
