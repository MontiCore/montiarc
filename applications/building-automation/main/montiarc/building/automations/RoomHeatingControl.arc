/* (c) https://github.com/MontiCore/monticore */
package building.automations;

import building.controller.PIDController;

component RoomHeatingControl {

  // Input ports
  port sync in double tRoom;           // Room temperature measurement
  port in double tSetRoom;

  // Output ports
  port sync out double heatingControl; // Heating control signal (0-100)

  // Subcomponents for control logic
  PIDController pid;
  Hold<double> setpointHold(21.0);

  tSetRoom -> setpointHold.set;

  tRoom -> pid.variable;
  setpointHold.value -> pid.setpoint;
  pid.output -> heatingControl;
}
