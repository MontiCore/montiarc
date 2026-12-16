/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RDConverterTest {

  @ParameterizedTest
  @CsvSource({
      // degrees -> radians
      "0.0, 0.0",
      "0.7853981633974483, 45.0",
      "1.5707963267948966, 90.0",
      "2.356194490192345, 135.0",
      "3.141592653589793, 180.0",
      "3.9269908169872414, 225.0",
      "4.71238898038469, 270.0",
      "5.497787143782138, 315.0",
      "6.283185307179586, 360.0",
      "1.4870205226991688, 85.2",
  })
  public void testRDConverter(double radians, double expectedResultInDegrees) {
    RDConverterComp sut = new RDConverterCompBuilder().setName("sut").build();
    PortObserver<Double> portObserver_result = new PortObserver<>();
    sut.port_degrees().connect(portObserver_result);

    sut.port_radians().receive(Message.of(radians));
    sut.port_radians().receive(Tick.get());
    sut.runToCompletion();

    assertEquals(expectedResultInDegrees, portObserver_result.getObservedValues().get(0));
  }
}
