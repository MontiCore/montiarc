/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static montiarc.rte.msg.MessageFactory.msg;
import static montiarc.rte.msg.MessageFactory.tk;

public class SqrtTest {

  @ParameterizedTest
  @MethodSource("inputs")
  public void testSqrt(List<Message<Double>> inputs, List<Boolean> expectedNegativeInputs, List<Double> expectedResults) {
    SqrtComp sut = new SqrtCompBuilder().setName("sut").build();
    PortObserver<Double> result = new PortObserver<>();
    PortObserver<Boolean> negativeInput = new PortObserver<>();
    sut.port_negativeInput().connect(negativeInput);
    sut.port_r().connect(result);

    for (Message<Double> input : inputs) {
      sut.port_a().receive(input);
    }
    sut.runToCompletion();
    List<Double> observedResults = result.getObservedValues();
    List<Boolean> observedNegativeInputs = negativeInput.getObservedValues();
    
    Assertions.assertIterableEquals(expectedResults, observedResults);
    Assertions.assertIterableEquals(expectedNegativeInputs, observedNegativeInputs);
  }

  public static Stream<Arguments> inputs() {
  return Stream.of(
           // Test Valid
           Arguments.of(
             List.of(msg(64.0), tk(), msg(2.0), tk(), msg(3.0),tk()),
             List.of(false, false, false),
             List.of(8.0, 1.4142135623730951, 1.7320508075688772)
           ),
           //Test Invalid
           Arguments.of(
             List.of(msg(-5.0), tk()),
             List.of(true),
             List.of()
           )
         );
  }
}
