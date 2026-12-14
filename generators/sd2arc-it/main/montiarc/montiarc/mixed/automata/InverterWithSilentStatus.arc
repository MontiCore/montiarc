/* (c) https://github.com/MontiCore/monticore */
package montiarc.mixed.automata;

import montiarc.types.OnOff;

/**
 * Inverts events and never sends a message on its synchronous port.
 */
component InverterWithSilentStatus {

  port in OnOff i;
  port out OnOff o;
  port sync out OnOff status;

  automaton {
    initial state S;

    S -> S [i == OnOff.ON] i / {
      o = OnOff.OFF;
    }

    S -> S [i == OnOff.OFF] i / {
      o = OnOff.ON;
    }
  }
}
