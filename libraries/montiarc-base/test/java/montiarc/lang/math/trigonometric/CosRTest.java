/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CosRTest {

  /*
    * Test cases for the CosR component.
    * The test cases cover a range of angles in radians
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 1.0",
      "0.7853981633974483, 0.7071067811865476",
      "1.5707963267948966, 6.123233995736766E-17",
      "2.356194490192345, -0.7071067811865475",
      "3.141592653589793, -1.0",
      "3.9269908169872414, -0.7071067811865477",
      "4.71238898038469, -1.8369701987210297E-16",
      "5.497787143782138, 0.7071067811865474",
      "6.283185307179586, 1.0",
      "1.4870205226991688, 0.08367784333231544"
  })
  public void testCosR(double radians, double expectedResult) {
    CosRComp sut = new CosRCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);

    sut.port_radians().receive(Message.of(radians));
    sut.port_radians().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
  }
}
