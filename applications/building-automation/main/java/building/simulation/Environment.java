/* (c) https://github.com/MontiCore/monticore */
package building.simulation;

import building.properties.Location;

public class Environment extends EnvironmentTOP {

  public double ambientTemperature;
  public double roomTemperature;

  public static Environment from(double ambientTemperature, double roomTemperature) {
    Environment env = new Environment();
    env.ambientTemperature = ambientTemperature;
    env.roomTemperature = roomTemperature;
    return env;
  }

  @Override
  public double getTemperatureAt(Location location) {
    if (location.x < 10 && location.y < 10 && location.z < 5 && location.x > 0 && location.y > 0 && location.z > 0) {
      return roomTemperature;
    }
    return ambientTemperature;
  }
}
