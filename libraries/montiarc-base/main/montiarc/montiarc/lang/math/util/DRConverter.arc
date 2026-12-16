/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

/**
 * This component converts degrees to radians.
 */
component DRConverter {
  port sync in double degrees;
  port sync out double radians;

  compute {
    radians = Math.toRadians(degrees);
  }
}
