/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

/**
 * This component converts radians to degrees.
 */
component RDConverter {
  port sync in double radians;
  port sync out double degrees;

  compute {
    degrees = Math.toDegrees(radians);
  }
}
