/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

/**
 * This component sends a constant false value after a specified delay.
 */
component ConstFalse(int delay) {

  port sync out boolean q;

  int n = 0;

  compute {
    if(delay < 0) {
      // if the delay is negative, nothing will be sent
    }
    else {
      if(n < delay) {
        // nothing will be sent, increase n by 1
        n = n + 1;
      }
      else {
        // send false
        q = false;
        n = 0;
      }
    }
  }
}
