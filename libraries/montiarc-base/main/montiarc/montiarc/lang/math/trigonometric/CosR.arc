/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

/*
 * CosR computes the cosine of an angle in radians.
 * It uses the Math.cos() function to compute the cosine.
 */
component CosR {
  port sync in double radians;
  port sync out double r;

  compute {
    r = Math.cos(radians);
  }
}
