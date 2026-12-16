/* (c) https://github.com/MontiCore/monticore */
package montiarc.rte;

import montiarc.rte.scheduling.CoordinatingScheduler;

import java.time.LocalDateTime;
import java.util.Objects;

public class Simulation {

  /**
   * The coordinating scheduler of the currently running simulation
   */
  public static CoordinatingScheduler coordinatingScheduler;

  /**
   * Should be used only for logs and other non-functional contexts.
   * It can overflow.
   */
  public static long ticks = 0;

  /**
   * The simulated time that passes with every tick in nanoseconds.
   */
  public static long nanosecondsPerTick = 0;

  /**
   * The current date and time in the simulation world.
   */
  protected static LocalDateTime currentDateTime = LocalDateTime.now();

  /**
   * Whether the simulation date and time follows the system clock instead of advancing by a fixed duration.
   */
  protected static boolean useSystemTime = true;

  /**
   * Initializes the clock of a simulation.
   *
   * @param tickLength the simulated duration of a tick in nanoseconds;
   *                   if zero, the system time is used
   */
  public static synchronized void initializeTime(long tickLength) {
    initializeTime(LocalDateTime.now(), tickLength, 0);
  }

  /**
   * Initializes the clock of a simulation, preserving the effective tick length used by existing runtime clients.
   *
   * @param simulatedTickLength the simulated duration of a tick in nanoseconds;
   *                            if zero, the system time is used
   * @param simulationTickLength the real-world duration between ticks in nanoseconds, used as the effective
   *                             tick length when no simulated duration is configured
   */
  public static synchronized void initializeTime(long simulatedTickLength, long simulationTickLength) {
    initializeTime(LocalDateTime.now(), simulatedTickLength, simulationTickLength);
  }

  /**
   * Initializes the clock of a simulation with an explicitly configured start date and time.
   *
   * @param startDateTime       the date and time at which the simulation starts
   * @param simulatedTickLength the simulated duration of a tick in nanoseconds;
   *                            if zero, the system time is used
   * @param simulationTickLength the real-world duration between ticks in nanoseconds, used as the effective
   *                             tick length when no simulated duration is configured
   */
  public static synchronized void initializeTime(LocalDateTime startDateTime,
                                                 long simulatedTickLength,
                                                 long simulationTickLength) {
    currentDateTime = Objects.requireNonNull(startDateTime);
    useSystemTime = simulatedTickLength <= 0;
    nanosecondsPerTick = useSystemTime ? simulationTickLength : simulatedTickLength;
  }

  /**
   * Advances the simulation by one tick, updating both the tick counter and the current date and time.
   */
  public static synchronized void advanceTick() {
    ticks++;
    currentDateTime = useSystemTime
      ? LocalDateTime.now()
      : currentDateTime.plusNanos(nanosecondsPerTick);
  }

  public static synchronized LocalDateTime getCurrentDateTime() {
    return currentDateTime;
  }
}
