/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.lang.storage.RetrieveCommand;
import montiarc.lang.storage.RetrieveResult;
import montiarc.lang.storage.RetrieveType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A circular buffer implementation in MontiArc.
 * A fixed-size buffer that overwrites the oldest data when full
 *
 * @param <T> the type of data to be stored in the buffer
 * @param size the size of the buffer
 */
component CircularBuffer<T>(int size) {
  port in T i;
  port in RetrieveCommand command;
  port out RetrieveResult<T> o;

  List<T> buffer = ArrayList.ArrayList();

  automaton {
    initial state S;

    S -> S i / {
      if (buffer.size() < size) {
        buffer.add(i);
      } else {
        buffer.remove(0);
        buffer.add(i);
      }
    }

    S -> S command / {
      if (buffer.size() > 0) {
        if(command.retrieveType == RetrieveType.ITEM) {
          if(command.index != null) {
            RetrieveResult<T> retrieveResult = RetrieveResult.RetrieveResult();
            retrieveResult.item = Optional.of(buffer.get(command.index.get()));
            o = retrieveResult;
          }
        }
        else {
          RetrieveResult<T> retrieveResult = RetrieveResult.RetrieveResult();
          retrieveResult.itemList = Optional.of(buffer);
          o = retrieveResult;
        }
      }
    }
  }
}
