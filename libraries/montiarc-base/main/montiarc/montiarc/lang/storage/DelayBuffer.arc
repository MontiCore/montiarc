/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.lang.storage.DelayedItem;
import montiarc.lang.logic.gate.ConstTrue;
import java.util.ArrayList;
import java.util.List;

/*
 * A delay buffer implementation in MontiArc.
 * A fixed-size buffer that delays the data by a given number of ticks
 * Data that is received while the buffer is full is dropped
 * The delay is implemented by storing the data in a list and removing it after the delay
 */
component DelayBuffer<T>(int delay, int bufferSize) {
  port in T i;
  port out T o;

  DelayBufferController<T> controller(delay, bufferSize);
  ConstTrue signalSender(0);

  signalSender.q -> controller.tickSignal;
  i -> controller.input;
  controller.output -> o;

  component DelayBufferController<T>(int delay, int bufferSize) {
    port in T input;
    port in boolean tickSignal;
    port out T output;

    List<DelayedItem<T>> buffer = ArrayList.ArrayList();
    automaton {
      initial state S;
      S -> S tickSignal / {
        if(buffer.size() > 0) {
          int size = buffer.size();
          /* delayCount is the number of ticks the item has been in the buffer
           * For each tick, the delayCount is increased by 1
           */
          for(int i = 0; i < size; i++) {
            DelayedItem<T> item = buffer.get(i);
            item.delayCount = item.delayCount + 1;
          }
          /* If the delayCount is equal to the delay, the item is removed from the buffer
           * and sent to the output
           */
          List<DelayedItem<T>> tmpBuffer = ArrayList.ArrayList();
          for(int i = 0; i < size; i++) {
            DelayedItem<T> item = buffer.get(i);
            if(item.delayCount <= delay) {
              tmpBuffer.add(item);
            }
            else {
              output = item.item;
            }
          }
          buffer = tmpBuffer;
        }
      }

      S -> S input / {
        // drop the data if the buffer is full
        if(buffer.size() < bufferSize) {
          DelayedItem<T> item = DelayedItem.DelayedItem();
          item.item = input;
          item.delayCount = 0;
          buffer.add(item);
        }
      }
    }
  }
}
