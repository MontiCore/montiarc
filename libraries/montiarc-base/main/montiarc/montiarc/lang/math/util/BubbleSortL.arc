/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import java.util.ArrayList;
import java.util.List;

/**
 * BubbleSortL sorts a list of longs using the bubble sort algorithm.
 * It takes an unsorted list as input and produces a sorted list as output.
 * The bubble sort algorithm repeatedly steps through the list, compares adjacent elements,
 * and swaps them if they are in the wrong order. The pass through the list is repeated until
 * the list is sorted.
 */
component BubbleSortL {
  port sync in List<long> unsortedList;
  port sync out List<long> sortedList;

  compute {
    List<long> result = ArrayList.ArrayList();
    result = ArrayList.ArrayList(unsortedList);
    int n = result.size();
    for (int i = 0; i < n ; i++) {
      for (int j = 1; j < (n - i); j++) {
        if (result.get(j - 1) > result.get(j)) {
          long temp = result.get(j - 1);
          result.set(j - 1, result.get(j));
          result.set(j,temp);
        }
      }
    }
    sortedList = result;
  }
}
