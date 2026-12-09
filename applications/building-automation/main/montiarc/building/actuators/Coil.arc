/* (c) https://github.com/MontiCore/monticore */
package building.actuators;

import java.lang.Math;

/*
  Heating coil power in watts
*/
component Coil(double power = 5000) {
  port sync in double control;
  port sync out double heatingPower;

  compute {
    heatingPower = Math.max(0, Math.min(100, control)) * power / 100;
  }
}
