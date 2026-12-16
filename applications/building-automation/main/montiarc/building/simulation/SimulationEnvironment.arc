/* (c) https://github.com/MontiCore/monticore */
package building.simulation;

import building.simulation.Environment;
import montiarc.lang.Simulation;
import java.lang.Math;

/*
  Simulation model for a thermal zone and periodic ambient temperature
  simulation.

  The ambient temperature is simulated as daily periodic cosine ranging
  between `temp_max` and `temp_min`.

  The thermal zone is roughly parametrized as follows:
  Zone volume: 10m x 10m x 5m
  Outer wall area plus roof ares: 4 x 10m x 5m + 10m x 10m
  Thermal insulation factor U: 0.4 W/(m^2 K)
*/
component SimulationEnvironment(double minAmbientTemperature = -5.0, double maxAmbientTemperature = 10.0) {
  port sync out Environment environment;
  port sync in double heaterPowerInput;

  double ambientTemperature = -5.0;
  double roomTemperature = 20.0;
  double heaterTemperature = roomTemperature;

  // CONSTANTS
  // Zone volume * air density * heat capacity of air * heat capacity of walls/furniture
  double roomHeatCapacity = 10 * 10 * 5 * 1.225 * 1000 * 9;
  // Outer area times thermal insulation
  double heatTransferCoefficient = (4 * 10 * 5 + 10 * 10) * 0.4;
  //
  int heaterHeatTransferCoefficient = 100;
  double t = 0;

  init {
    environment = Environment.from(ambientTemperature, roomTemperature);
  }

  <<delayed>> compute {
    // dt in seconds
    double dt = Simulation.getTickLength().getInMilliseconds() / 1000.0;

    heaterTemperature = heaterTemperature +
            dt * (heaterHeatTransferCoefficient * (roomTemperature - heaterTemperature) +
                    heaterPowerInput) / (roomHeatCapacity * 0.2);

    // Update room Temperature
    roomTemperature = roomTemperature +
            dt * (heatTransferCoefficient * (ambientTemperature - roomTemperature) +
                    heaterHeatTransferCoefficient * (heaterTemperature - roomTemperature)) / roomHeatCapacity;

    // Update ambient temperature (day/night cycle)
    ambientTemperature = -((maxAmbientTemperature - minAmbientTemperature) / 2.0) *
            Math.cos(2 * Math.PI * t / (24 * 60 * 60)) +
            minAmbientTemperature + (maxAmbientTemperature - minAmbientTemperature) / 2.0;


    t += dt;
    environment = Environment.from(ambientTemperature, roomTemperature);
  }
}
