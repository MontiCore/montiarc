/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.util;

import java.util.ArrayList;
import java.util.List;

/**
 * BubbleSortI sorts a list of integers using the bubble sort algorithm.
 * It takes an unsorted list as input and produces a sorted list as output.
 * The bubble sort algorithm repeatedly steps through the list, compares adjacent elements,
 * and swaps them if they are in the wrong order. The pass through the list is repeated until
 * the list is sorted.
 */
component BubbleSortI {
  port sync in List<int> unsortedList;
  port sync out List<int> sortedList;
  compute {
    List<int> result = ArrayList.ArrayList();
    result = ArrayList.ArrayList(unsortedList);
    int n = result.size();
    for (int i = 0; i < n ; i++) {
      for (int j = 1; j < (n - i); j++) {
        if (result.get(j - 1) > result.get(j)) {
          int temp = result.get(j - 1);
          result.set(j - 1, result.get(j));
          result.set(j,temp);
        }
      }
    }
    sortedList = result;
  }
}
