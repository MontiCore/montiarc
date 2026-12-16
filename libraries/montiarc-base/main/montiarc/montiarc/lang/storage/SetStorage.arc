/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.lang.storage.StorageSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * SetStorage is a component that specifies a set of items
 * It allows adding, removing, and retrieving items from the list
 *
 * @param <T> the type of data to be stored in the set
 */
component SetStorage<T> {
  port in T addItem;
  port in T checkItem;
  port in T removeItem;
  port in boolean getSize;
  port in boolean retrieveAll;
  port in boolean clear;
  port out int size;
  port out boolean isItemPresent;
  port out StorageSet<T> retrievedSet;

  Set<T> data = HashSet.HashSet();

  automaton {
    initial state S;

    S -> S addItem / {
      data.add(addItem);
    }

    S -> S checkItem / {
      Iterator<T> iterator = data.iterator();
      while (true) {
        if(iterator.hasNext()) {
          T item = iterator.next();
          if(item == checkItem) {
            isItemPresent = true;
            break;
          }
        }
        else {
          isItemPresent = false;
          break;
        }
      }
    }

    S -> S removeItem / {
      Iterator<T> iterator = data.iterator();
      Set<T> temp = HashSet.HashSet();
      while(iterator.hasNext()) {
        T item = iterator.next();
        if(item != removeItem) {
          temp.add(item);
        }
      }
      data = temp;
    }

    S -> S [getSize] getSize / {
      size = data.size();
    }

    S -> S [retrieveAll] retrieveAll / {
      StorageSet<T> output = StorageSet.StorageSet();
      output.set = data;
      output.size = data.size();
      retrievedSet = output;
    }

    S -> S [clear] clear / {
      Set<T> temp = HashSet.HashSet();
      data = temp;
    }
  }
}
