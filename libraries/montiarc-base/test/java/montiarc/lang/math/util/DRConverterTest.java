/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DRConverterTest {

  @ParameterizedTest
  @CsvSource({
      // degrees -> radians
      "0.0, 0.0",
      "45.0, 0.7853981633974483",
      "90.0, 1.5707963267948966",
      "135.0, 2.356194490192345",
      "180.0, 3.141592653589793",
      "225.0, 3.9269908169872414",
      "270.0, 4.71238898038469",
      "315.0, 5.497787143782138",
      "360.0, 6.283185307179586",
      "85.2, 1.4870205226991688",
  })
  public void testDRConverter(double degrees, double expectedResultInRadians) {
  DRConverterComp sut = new DRConverterCompBuilder().setName("sut").build();
  PortObserver<Double> portObserver_result = new PortObserver<>();
  sut.port_radians().connect(portObserver_result);

  sut.port_degrees().receive(Message.of(degrees));
  sut.port_degrees().receive(Tick.get());
  sut.runToCompletion();

  assertEquals(expectedResultInRadians, portObserver_result.getObservedValues().get(0));
  }
}
