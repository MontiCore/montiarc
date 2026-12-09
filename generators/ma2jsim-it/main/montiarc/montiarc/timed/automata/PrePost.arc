/* (c) https://github.com/MontiCore/monticore */
package montiarc.timed.automata;

import montiarc.types.OnOff;

component PrePost {

  port in OnOff i;
  port out OnOff o;

  pre: i == OnOff.ON || i == OnOff.OFF;
  post: i == o;
}
