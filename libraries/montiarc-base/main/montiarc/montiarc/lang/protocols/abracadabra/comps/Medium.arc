/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.math.arithmetic.Random;
import montiarc.lang.storage.FIFOQueue;
import montiarc.lang.logic.gate.ConstTrue;

/**
  * This component models the unreliable medium Service in Abracadabra Protocol in FOCUS Sec.11
  * The Medium is connectionless, bidirectional and transparent
  * Messages may not be corrupted, duplicated, reordered or created
  * @param <K> The type of the messages to send.
  * @param <V> The type of the received messages.
  * @param lossrate The loss rate of the medium, between 0 and 100
  */
component Medium<K,V>(int lossrate) {
  port in K inputA;
  port in V inputB;
  port out K outputA;
  port out V outputB;

  montiarc.lang.Delay<K> delayA;
  montiarc.lang.Delay<V> delayB;

  // Direction A
  MessageProcessor<K> processorA(lossrate);
  inputA -> processorA.input;
  processorA.output -> delayA.i;
  delayA.o -> outputA;

  // Direction B
  MessageProcessor<V> processorB(lossrate);
  inputB -> processorB.input;
  processorB.output -> delayB.i;
  delayB.o -> outputB;

  component MessageProcessor<T>(int lossrate) {
    port in T input;
    port out T output;

    automaton {
      initial state S;

      S -> S input / {
        double randomNumber = Math.random();
        if((randomNumber*100) < lossrate) {
          // message is lost, do nothing
        }
        else {
          // message is not lost
          output = input;
        }
      }
    }
  }
}
