/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This Component calculates the square root of the input number
 * and returns the result
 * Imaginary number is not supported
 * If the input is negative, it outputs a true via port negativeInput
 */
component Sqrt {
  port sync in double a;
  port sync out double r;
  port sync out boolean negativeInput;

  compute {
    if(a < 0) {
      negativeInput = true;
    }
    else {
      r = Math.sqrt(a);
      negativeInput = false;
    }
  }
}
