/* (c) https://github.com/MontiCore/monticore */
package building.automations;

import library.controller.PIDController;

component RoomHeatingControl {

  // Input ports
  port sync in double tRoom;           // Room temperature measurement
  port in double tSetRoom;

  // Output ports
  port sync out double heatingControl; // Heating control signal (0-100)

  // Subcomponents for control logic
  PIDController pid;
  Buffer<double> setpointBuffer(21.0);

  tSetRoom -> setpointBuffer.set;

  tRoom -> pid.variable;
  setpointBuffer.value -> pid.setpoint;
  pid.output -> heatingControl;
}
