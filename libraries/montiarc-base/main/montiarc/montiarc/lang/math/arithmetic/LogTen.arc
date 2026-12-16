/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This component computes the base 10 logarithm of a given number.
 * If the number is not positive, there is no result and it outputs a true via port invalidInput
 */
component LogTen {
  port sync in double a;
  port sync out double r;
  port sync out boolean invalidInput;

  compute {
    if (a > 0) {
      r = Math.log10(a);
      invalidInput = false;
    }
    else {
      invalidInput = true;
    }
  }
}
