/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class DateTimeTest {

  @Test
  void shouldAdaptJavaLocalDateTime() {
    LocalDateTime javaDateTime = LocalDateTime.of(2026, 12, 6, 14, 35, 42, 123_456_789);
    DateTime dateTime = new DateTime(javaDateTime);

    assertThat(dateTime.getYear()).isEqualTo(2026);
    assertThat(dateTime.getMonth()).isEqualTo(12);
    assertThat(dateTime.getDayOfMonth()).isEqualTo(6);
    assertThat(dateTime.getHour()).isEqualTo(14);
    assertThat(dateTime.getMinute()).isEqualTo(35);
    assertThat(dateTime.getSecond()).isEqualTo(42);
    assertThat(dateTime.getNanosecond()).isEqualTo(123_456_789);
  }

  @Test
  void shouldExposeRuntimeDateTimeAsSnapshot() {
    LocalDateTime start = LocalDateTime.of(2026, 12, 6, 14, 35, 42, 123_456_789);
    montiarc.rte.Simulation.initializeTime(start, 1_000_000_000L, 0);

    DateTime snapshot = Simulation.getCurrentDateTime();
    montiarc.rte.Simulation.advanceTick();

    assertThat(snapshot).isEqualTo(new DateTime(start));
    assertThat(Simulation.getCurrentDateTime()).isEqualTo(new DateTime(start.plusSeconds(1)));
  }
}
