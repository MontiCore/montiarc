/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.lang.storage.StorageList;
import java.util.ArrayList;
import java.util.List;

/**
 * ListStorage is a component that specifies a list of items
 * It allows adding, removing, and retrieving items from the list
 *
 * @param <T> the type of data to be stored in the list
 */
component ListStorage<T> {
  port in T add;
  port in int fetchIndex;
  port in int removeIndex;
  port in boolean retrieveAll;
  port in boolean getSize;
  port out T retrievedItem;
  port out int size;
  port out StorageList<T> retrievedList;

  List<T> data = ArrayList.ArrayList();

  automaton {
    initial state S;

    S -> S add / {
      data.add(add);
    }

    S -> S removeIndex / {
      data.remove(removeIndex);
    }

    S -> S fetchIndex / {
      retrievedItem = data.get(fetchIndex);
    }

    S -> S [retrieveAll == true] retrieveAll / {
      StorageList<T> output = StorageList.StorageList();
      output.list = data;
      output.size = data.size();
      retrievedList = output;
    }

    S -> S [getSize] getSize / {
      size = data.size();
    }
  }
}
