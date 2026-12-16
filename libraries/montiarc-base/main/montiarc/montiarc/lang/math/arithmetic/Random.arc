/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

/**
  * This Component returns random number between 0 and 1 by receiving a boolean of true in port generate.
  */
component Random {
  port sync in boolean generate;
  port sync out double r;

  compute {
    if(generate) {
      r = Math.random();
    }
  }
}
