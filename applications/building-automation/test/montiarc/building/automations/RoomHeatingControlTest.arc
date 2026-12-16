/* (c) https://github.com/MontiCore/monticore */
package building.automations;

import building.actuators.Coil;
import building.properties.Location;
import building.sensors.TempSensor;
import building.simulation.SimulationEnvironment;
import montiarc.maunit.api.Assertions;
import montiarc.maunit.api.Emit;

/**
 * Simulates the heating of a room for two days, with one tick per minute.
 * The room has 20 degrees initially. The radiator reacts slowly, hence the temperature overshoots at first.
 * After one day, the setpoint must be kept regardless of the ambient temperature.
 */
<<test, ticks=2880, simulatedTickLength=60000000000l>>
component RoomHeatingControlTest {
  SimulationEnvironment env;
  TempSensor sensor(Location.at(1, 1, 1));
  Emit<double> setpoint(21.0);
  RoomHeatingControl sut;
  Coil coil;

  env.environment -> sensor.environment;
  sensor.temperature -> sut.tRoom, assertTemperature.actual;
  setpoint.out -> sut.tSetRoom;
  sut.heatingControl -> coil.control;
  coil.heatingPower -> env.heaterPowerInput;

  component AssertTemperature assertTemperature {
    port sync in double actual;

    int tick = 0;

    compute {
      tick++;
      // allow one day to settle
      if (tick > 1440) {
        Assertions.assertTrue(actual > 20.9 && actual < 21.1, "Temperature is " + actual + " in tick " + tick);
      }
    }
  }
}
