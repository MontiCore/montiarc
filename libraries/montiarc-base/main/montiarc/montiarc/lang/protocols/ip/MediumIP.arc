/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.ip;

import montiarc.lang.storage.DelayBuffer;
import montiarc.lang.Delay;

/**
  * This component implements Internet Protocol as medium with two channels in each direction.
  * The channels are implemented as delay buffers with a given latency and capacity.
  * The messages are processed by a load balancer which distributes the messages to the two channels.
  * The messages are merged at the end of each channel and sent to the output.
 *
 * @param <K> The type of the messages in Direction A.
 * @param <V> The type of the messages in Direction B.
 * @param latencyChannel1 The latency of channel 1 in ticks.
 * @param capacityChannel1 The number of messages channel 1 can hold, further ones are dropped.
 * @param latencyChannel2 The latency of channel 2 in ticks.
 * @param capacityChannel2 The number of messages channel 2 can hold, further ones are dropped.
 * @param lossrate The loss rate of the channel in percent.
 */
component MediumIP<K, V>(int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2, int lossrate) {
  port in K inputA;
  port in V inputB;
  port out K outputA;
  port out V outputB;

  // Direction A
  DelayBuffer<K> bufferA1(latencyChannel1, capacityChannel1);
  DelayBuffer<K> bufferA2(latencyChannel2, capacityChannel2);
  MessageProcessor<K> processorA(lossrate);
  MessageMerger<K> mergerA;
  Delay<K> delayA;

  inputA -> processorA.input;
  processorA.output1 -> bufferA1.i;
  processorA.output2 -> bufferA2.i;
  bufferA1.o -> mergerA.input1;
  bufferA2.o -> mergerA.input2;
  mergerA.output -> delayA.i;
  delayA.o -> outputA;

  // Direction B
  DelayBuffer<V> bufferB1(latencyChannel1, capacityChannel1);
  DelayBuffer<V> bufferB2(latencyChannel2, capacityChannel2);
  MessageProcessor<V> processorB(lossrate);
  MessageMerger<V> mergerB;
  Delay<V> delayB;

  inputB -> processorB.input;
  processorB.output1 -> bufferB1.i;
  processorB.output2 -> bufferB2.i;
  bufferB1.o -> mergerB.input1;
  bufferB2.o -> mergerB.input2;
  mergerB.output -> delayB.i;
  delayB.o -> outputB;

  component MessageProcessor<T>(int lossrate) {
    port in T input;
    port out T output1;
    port out T output2;

    automaton {
      initial state S;

      S -> S input / {
        double randomNumber = Math.random();
        if((randomNumber*100) < lossrate) {
          // message is lost, do nothing
        }
        else {
          // message is not lost
          // Model the loadbalancer in IP, independent of the loss
          if(Math.random() < 0.5) {
            // message is not lost
              output1 = input;
          }
          else {
            // message is not lost
            output2 = input;
          }
        }
      }
    }
  }

  component MessageMerger<T> {
    port in T input1;
    port in T input2;
    port out T output;

    automaton {
      initial state S;

      S -> S input1 / {
        output = input1;
      }

      S -> S input2 / {
        output = input2;
      }
    }
  }
}
