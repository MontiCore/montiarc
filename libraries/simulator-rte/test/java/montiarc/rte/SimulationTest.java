/* (c) https://github.com/MontiCore/monticore */
package montiarc.rte;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SimulationTest {

  @Test
  void shouldAdvanceByConfiguredTickLength() {
    LocalDateTime start = LocalDateTime.of(2026, 12, 6, 12, 30, 0, 123);
    long simulatedTickLength = 1_000_000_456L;
    Simulation.initializeTime(start, simulatedTickLength, 1_000_000L);
    Simulation.ticks = 0;

    Simulation.advanceTick();

    assertThat(Simulation.nanosecondsPerTick).isEqualTo(simulatedTickLength);
    assertThat(Simulation.getCurrentDateTime()).isEqualTo(start.plusNanos(simulatedTickLength));
    assertThat(Simulation.ticks).isEqualTo(1);
  }

  @Test
  void shouldUseSystemTimeIfTickLengthIsZero() {
    Simulation.initializeTime(0);
    Simulation.ticks = 0;

    LocalDateTime beforeTick = LocalDateTime.now();
    Simulation.advanceTick();
    LocalDateTime afterTick = LocalDateTime.now();

    assertThat(Simulation.getCurrentDateTime()).isBetween(beforeTick, afterTick);
    assertThat(Simulation.ticks).isEqualTo(1);
  }

  @Test
  void shouldPreserveEffectiveTickLengthWhileUsingSystemTime() {
    long simulationTickLength = 1_000_000L;
    Simulation.initializeTime(0, simulationTickLength);
    Simulation.ticks = 0;

    LocalDateTime beforeTick = LocalDateTime.now();
    Simulation.advanceTick();
    LocalDateTime afterTick = LocalDateTime.now();

    assertThat(Simulation.nanosecondsPerTick).isEqualTo(simulationTickLength);
    assertThat(Simulation.getCurrentDateTime()).isBetween(beforeTick, afterTick);
    assertThat(Simulation.ticks).isEqualTo(1);
  }
}
