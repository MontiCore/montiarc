/* (c) https://github.com/MontiCore/monticore */
package building.simulation;

import building.sensors.TempSensor;
import building.sensors.Button;
import building.actuators.Fan;
import building.actuators.Coil;
import building.automations.RoomHeatingControl;
import montiarc.maunit.api.Emit;
import building.properties.Location;

<<deploy>> component DeploySimulation {
  SimulationEnvironment env;
  RoomHeatingControl control;
  Coil coil;
  Emit<double> heatingSetpoint(21.0);
  TempSensor tRoomSensor(Location.at(1, 1, 1));

  env.environment -> tRoomSensor.environment;

  tRoomSensor.temperature -> control.tRoom;
  heatingSetpoint.out -> control.tSetRoom;
  control.heatingControl -> coil.control;

  coil.heatingPower -> env.heaterPowerInput;
}
