/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang. storage;

import java.util.ArrayList;
import java.util.List;

/**
 * FIFOQueue is a component that specifies a first-in-first-out (FIFO) queue
 */
component FIFOQueue<T>(int capacity) {
  port in T enqueue;
  port in boolean doDequeue;
  port out T dequeued;
  port out boolean isEmpty;
  port out boolean isFull;

  List<T> data = ArrayList.ArrayList();

  automaton {
    initial state S;

    S -> S enqueue / {
      if (data.size() < capacity) {
        data.add(enqueue);
      }
      else {
        isFull = true;
      }
    }

    S -> S doDequeue / {
      if (data.size() > 0) {
        dequeued = data.get(0);
        data.remove(0);
      }
      else {
        isEmpty = true;
      }
    }
  }
}
