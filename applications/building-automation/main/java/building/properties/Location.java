/* (c) https://github.com/MontiCore/monticore */
package building.properties;

public class Location extends LocationTOP {

  public Location() {
    this(0, 0, 0);
  }

  protected Location(double x, double y, double z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  public static Location at(double x, double y, double z) {
    return new Location(x, y, z);
  }
}
