/* (c) https://github.com/MontiCore/monticore */
package elevator;

import elevator.Commands.LiftCMD;

/**
 * The lift receives commands as events and reports its movement on the
 * synchronous outputs up and down in every step.
 */
component Lift {

  port in LiftCMD cmd;
  port sync out Boolean up;
  port sync out Boolean down;

  automaton {
    initial state Wait;
    state Up;
    state Down;

    // react to commands
    Wait -> Up [cmd == LiftCMD.UP] cmd;
    Wait -> Down [cmd == LiftCMD.DOWN] cmd;
    Up -> Wait [cmd == LiftCMD.STOP] cmd;
    Up -> Down [cmd == LiftCMD.DOWN] cmd;
    Down -> Wait [cmd == LiftCMD.STOP] cmd;
    Down -> Up [cmd == LiftCMD.UP] cmd;

    // report the movement once per step
    Wait -> Wait / {
      up = false;
      down = false;
    }
    Up -> Up / {
      up = true;
      down = false;
    }
    Down -> Down / {
      up = false;
      down = true;
    }
  }
}
