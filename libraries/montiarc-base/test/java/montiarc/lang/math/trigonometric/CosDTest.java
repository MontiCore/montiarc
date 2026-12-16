/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CosDTest {

  /*
   * The CosDTest class is a unit test for the CosDComp component, which calculates the cosine of an angle in degrees.
   * It uses JUnit 5 for testing and parameterized tests to check various angles and their expected cosine values.
   * Several special results are not the correct cosine values due to IEEE-654, but are used to test the component's behavior.
   */
  @ParameterizedTest
  @CsvSource({
      "0.0, 1.0",
      "45.0, 0.7071067811865476",
      "90.0, 6.123233995736766E-17",
      "135.0, -0.7071067811865475",
      "180.0, -1.0",
      "225.0, -0.7071067811865477",
      "270.0, -1.8369701987210297E-16",
      "315.0, 0.7071067811865474",
      "360.0, 1.0",
      "85.2, 0.08367784333231544",
  })
  public void testCosD(double degrees, double expectedResult) {
    CosDComp sut = new CosDCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_r().connect(portObserver_result);

    sut.port_degrees().receive(Message.of(degrees));
    sut.port_degrees().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResult, portObserver_result.getObservedValues().get(0));
  }
}
