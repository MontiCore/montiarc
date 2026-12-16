/* (c) https://github.com/MontiCore/monticore */
package montiarc.sync;

import com.google.common.base.Preconditions;
import montiarc.lang.DateTime;
import montiarc.lang.Simulation;
import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import montiarc.rte.tests.JSimTest;
import montiarc.types.OnOff;
import org.assertj.core.api.Assertions;
import org.codehaus.commons.nullanalysis.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static montiarc.rte.msg.MessageFactory.msg;
import static montiarc.rte.msg.MessageFactory.tk;

@JSimTest
class NoBehaviorTest {

  @Test
  void shouldTrackCurrentDateTimeAcrossTicks() {
    NoBehaviorComp sut = new NoBehaviorCompBuilder().setName("sut").build();
    LocalDateTime startDateTime = LocalDateTime.of(2026, 12, 6, 14, 0);

    sut.run(10, 60_000_000_000L, startDateTime);

    DateTime currentDateTime = Simulation.getCurrentDateTime();
    Assertions.assertThat(currentDateTime.getYear()).isEqualTo(2026);
    Assertions.assertThat(currentDateTime.getMonth()).isEqualTo(12);
    Assertions.assertThat(currentDateTime.getDayOfMonth()).isEqualTo(6);
    Assertions.assertThat(currentDateTime.getHour()).isEqualTo(14);
    Assertions.assertThat(currentDateTime.getMinute()).isEqualTo(10);
  }

  /**
   * @param input    the input stream on port i
   * @param expected the expected output stream on port o
   */
  @ParameterizedTest
  @MethodSource("io")
  void testIO(@NotNull List<Message<OnOff>> input,
              @NotNull List<Message<OnOff>> expected) {
    Preconditions.checkNotNull(input);
    Preconditions.checkNotNull(expected);

    // Given
    NoBehaviorComp sut = new NoBehaviorCompBuilder().setName("sut").build();
    PortObserver<OnOff> port_o = new PortObserver<>();

    sut.port_o().connect(port_o);

    // When
    for (Message<OnOff> msg : input) {
      sut.port_i().receive(msg);
    }

    sut.runToCompletion();

    // Then
    Assertions.assertThat(port_o.getObservedMessages()).containsExactlyElementsOf(expected);
  }

  static Stream<Arguments> io() {
    return Stream.of(
      Arguments.of(
        List.of(msg(OnOff.ON), tk(), msg(OnOff.ON)),
        List.of(tk())
      ),
      Arguments.of(
        List.of(msg(OnOff.ON), tk(), msg(OnOff.OFF)),
        List.of(tk())
      ),
      Arguments.of(
        List.of(msg(OnOff.OFF), tk(), msg(OnOff.ON)),
        List.of(tk())
      ),
      Arguments.of(
        List.of(msg(OnOff.OFF), tk(), msg(OnOff.OFF)),
        List.of(tk())
      ),
      Arguments.of(
        List.of(msg(OnOff.ON), tk(), msg(OnOff.ON), tk(), msg(OnOff.ON)),
        List.of(tk(), tk())
      ),
      Arguments.of(
        List.of(msg(OnOff.OFF), tk(), msg(OnOff.OFF), tk(), msg(OnOff.OFF)),
        List.of(tk(), tk())
      ));
  }
}
