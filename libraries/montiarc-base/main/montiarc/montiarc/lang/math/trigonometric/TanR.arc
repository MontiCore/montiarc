/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

/**
 * TanR computes the tangent of an angle in radians.
 * It uses the Math.tan() function to compute the tangent.
 */
component TanR {
  port sync in double radians;
  port sync out double r;

  compute {
    r = Math.tan(radians);
  }
}
