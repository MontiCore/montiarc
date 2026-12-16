/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

/*
 * SinR computes the sine of an angle in radians.
 * It uses the Math.sin() function to compute the sine.
 */
component SinR {
  port sync in double radians;
  port sync out double r;

  compute {
    r = Math.sin(radians);
  }
}
