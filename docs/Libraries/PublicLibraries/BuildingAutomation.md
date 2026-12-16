<!-- (c) https://github.com/MontiCore/monticore -->
# Building Automation

Components for heating control in buildings, including a simulated room to test them with.
The sources are available on [GitHub](https://github.com/MontiCore/montiarc/tree/dev/applications/building-automation).

```kotlin
montiarc("montiarc.applications:building-automation:7.10.0-SNAPSHOT")
```

## Example

The following component controls a radiator with a maximum power of 2000 W:

```montiarc
package smarthome;

import building.actuators.Coil;
import building.automations.RoomHeatingControl;

component Radiator {
  port sync in double tRoom;
  port in double setpoint;
  port sync out double power;

  RoomHeatingControl control;
  Coil coil(2000.0);

  tRoom -> control.tRoom;
  setpoint -> control.tSetRoom;
  control.heatingControl -> coil.control;
  coil.heatingPower -> power;
}
```

## Components

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`building.automations.RoomHeatingControl`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/automations/RoomHeatingControl.arc) | Controls the heating such that the room reaches the setpoint `tSetRoom`. The setpoint is kept until a new one is received and is initially 21 °C. `heatingControl` is in percent. | `double tRoom`, `double tSetRoom` | `double heatingControl` |
| [`building.actuators.Coil(double power=5000)`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/actuators/Coil.arc) | Heating coil with a maximum power in watts. `control` is in percent and limited to 0 to 100. | `double control` | `double heatingPower` |
| [`building.sensors.TempSensor(Location location)`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/sensors/TempSensor.arc) | Measures the temperature of the environment at the given location. | `Environment environment` | `double temperature` |
| [`building.controller.PIDController`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/controller/PIDController.arc) | PID controller with limits for the integral and the output. | `double setpoint, variable` | `double output` |
| [`building.simulation.SimulationEnvironment`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/simulation/SimulationEnvironment.arc) | Simulates the temperature of a room of 10 m x 10 m x 5 m and the ambient temperature over the course of a day. | `double heaterPowerInput` | `Environment environment` |
| [`building.simulation.DeploySimulation`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/simulation/DeploySimulation.arc) | Executable example that combines the components above. | – | – |

[`Fan`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/actuators/Fan.arc) and [`Button`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/montiarc/building/sensors/Button.arc) are placeholders without behavior.

### Parameters

All parameters are of type `double` and have default values.

| Component | Parameter | Default | Meaning |
| --- | --- | --- | --- |
| `PIDController` | `kp`, `ki`, `kd` | 8000, 0.5, 200000 | Proportional, integral, and derivative gain. The default values are chosen for the simulated room. |
| | `minIntegral`, `maxIntegral` | -100, 100 | Limits of the accumulated error. |
| | `minOutput`, `maxOutput` | 0, 100 | Limits of the output. |
| `SimulationEnvironment` | `minAmbientTemperature`, `maxAmbientTemperature` | -5, 10 | Lowest and highest ambient temperature of the day in °C. |

## Simulating

`PIDController` and `SimulationEnvironment` calculate with the simulated tick length, so choose it to match your system.
The test [`RoomHeatingControlTest`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/test/montiarc/building/automations/RoomHeatingControlTest.arc) shows how to test a controller against the simulated room, with one tick per minute over two days.

[`Deploy`](https://github.com/MontiCore/montiarc/blob/dev/applications/building-automation/main/java/building/simulation/Deploy.java) runs `DeploySimulation` with 10 simulated minutes per second and publishes the values of all output ports via MQTT, which requires a running MQTT broker.
