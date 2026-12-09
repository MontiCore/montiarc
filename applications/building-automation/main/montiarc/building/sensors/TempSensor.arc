/* (c) https://github.com/MontiCore/monticore */
package building.sensors;

import building.properties.Location;
import building.simulation.Environment;

component TempSensor(Location location) {
  port sync in Environment environment;
  port sync out double temperature;

  compute {
    temperature = environment.getTemperatureAt(location);
  }
}
