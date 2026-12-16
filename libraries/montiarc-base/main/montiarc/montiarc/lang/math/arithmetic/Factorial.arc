/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This component computes the factorial of a non-negative integer input.
 * It outputs the factorial result.
 */
component Factorial {
  port sync in int n;
  port sync out int r;

  compute {
    if (n < 0) {
      r = -1; // Error case for negative input
    }
    else if (n == 0 || n == 1) {
      r = 1;
    }
    else {
      int tmp = 1;
      for (int i = 2; i <= n; i++) {
        tmp *= i;
      }
      r = tmp;
    }
  }
}
