/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

/**
 * This component is used to trigger timeout event after a certain delay
 * when the control signal is true.
 * The triggerEvent is set to true when the delay is reached.
 *
 * @param maxDelay The maximum delay in ticks before the triggerEvent is triggered.
 */
component ToggleTrigger(int maxDelay) {
  port in boolean controlState;
  port in boolean tickSignal;
  port out boolean triggerEvent;

  boolean currentState = false;
  int currentTickCount = 0;

  automaton {
    initial state S;

    S -> S controlState / {
      currentState = controlState;
      currentTickCount = 0;
    }

    S -> S tickSignal / {
      if(currentState == true){
        if(currentTickCount < maxDelay){
          currentTickCount = currentTickCount + 1;
        }
        else{
          triggerEvent = true;
          currentTickCount = 0;
        }
      }
    }
  }
}
