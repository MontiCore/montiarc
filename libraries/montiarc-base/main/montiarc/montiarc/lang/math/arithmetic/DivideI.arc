/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

component DivideI {
  port sync in int a, b,
       sync out int r;
  port sync out boolean of;

  compute {
    r = a / b;
    of = a == Integer.MIN_VALUE && b == -1;
  }
}
