/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This component computes the logarithm of a number
 * It takes two inputs: the number a and the base
 * The number must be positive, the base must be positive and not 1
 * Otherwise, there is no result and it outputs a true via port invalidInput
 */
component Log {
  port sync in double a;
  port sync in double base;
  port sync out double r;
  port sync out boolean invalidInput;

  compute {
    if (a > 0 && base > 0 && base != 1) {
      r = Math.log(a) / Math.log(base);
      invalidInput = false;
    }
    else {
      invalidInput = true;
    }
  }
}
