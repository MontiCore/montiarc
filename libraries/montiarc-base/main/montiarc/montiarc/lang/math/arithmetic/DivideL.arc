/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

component DivideL {
  port sync in long a, b,
       sync out long r;
  port sync out boolean of;

  compute {
    r = a / b;
    of = a == Long.MIN_VALUE && b == -1;
  }
}
