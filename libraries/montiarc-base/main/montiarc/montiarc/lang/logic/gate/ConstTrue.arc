/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

/**
 * This component sends a constant true value after a specified delay.
 */
component ConstTrue(int delay) {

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
        // send true
        q = true;
        n = 0;
      }
    }
  }
}
