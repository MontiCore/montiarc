/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
 * This component computes the fibonacci number at position of non-negative integer input.
 */
component Fibonacci {
  port sync in int n;
  port sync out int r;

  compute {
    if (n < 0) {
      r = -1; // Error case for negative input
    }
    else if (n == 0) {
      r = 0;
    }
    else if (n == 1) {
      r = 1;
    }
    else {
      int a = 0;
      int b = 1;
      for (int i = 2; i <= n; i++) {
        int temp = a + b;
        a = b;
        b = temp;
      }
      r = b;
    }
  }
}
