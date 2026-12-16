/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This component computes the exponentiation of a number
 * It takes two inputs: the exponent and the base
 */
component Pow {
  port sync in double exponent;
  port sync in double base;
  port sync out double r;

  compute {
    r = Math.pow(base, exponent);
  }
}
