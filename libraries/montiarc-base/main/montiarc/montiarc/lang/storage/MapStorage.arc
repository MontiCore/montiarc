/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.lang.storage.MapItem;
import montiarc.lang.storage.StorageSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * MapStorage is a component that specifies a map of items
 * It allows adding, removing, and retrieving items from the map
 *
 * @param <K> the type of key to be used in the map
 * @param <V> the type of value to be used in the map
 */
component MapStorage<K,V> {
  port in MapItem<K,V> addItem;
  port in K retrieveItem;
  port in K removeItem;
  port in boolean getSize;
  port in boolean retrieveAll;
  port out MapItem<K,V> retrievedItem;
  port out int size;
  port out StorageSet<MapItem<K,V>> retrievedMap;

  Set<MapItem<K,V>> data = HashSet.HashSet();

  automaton {
    initial state S;
    S -> S addItem / {
      Iterator<MapItem<K,V>> iterator = data.iterator();
      /* There is no duplicate key in map allowed
       * This ensures that the later added item will replace the previous item with the same key
       */
      Set<MapItem<K,V>> temp = HashSet.HashSet();
      while(iterator.hasNext()) {
        MapItem<K,V> item = iterator.next();
        if(item.key != addItem.key) {
          temp.add(item);
        }
      }
      data = temp;
      data.add(addItem);
    }

    S -> S retrieveItem / {
      Iterator<MapItem<K,V>> iterator = data.iterator();
      while (true) {
        if(iterator.hasNext()) {
          MapItem<K,V> item = iterator.next();
          if(item.key == retrieveItem) {
            retrievedItem = item;
            break;
          }
        }
        else {
          retrievedItem = null;
          break;
        }
      }
    }

    S -> S removeItem / {
      Iterator<MapItem<K,V>> iterator = data.iterator();
      Set<MapItem<K,V>> temp = HashSet.HashSet();
      while(iterator.hasNext()) {
        MapItem<K,V> item = iterator.next();
        if(item.key != removeItem) {
          temp.add(item);
        }
      }
      data = temp;
    }

    S -> S [getSize] getSize / {
      size = data.size();
    }

    S -> S [retrieveAll] retrieveAll / {
      StorageSet<MapItem<K,V>> output = StorageSet.StorageSet();
      output.set = data;
      output.size = data.size();
      retrievedMap = output;
    }
  }
}
