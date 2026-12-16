/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.median;

import montiarc.lang.math.util.BubbleSortL;
import java.util.List;

/**
 * This component computes the median of a list of long values.
 * It takes a list of long values as input and returns the median as output.
 */
component MedianL {
  port sync in List<long> inputList;
  port sync out double r;

  // subcomponents
  BubbleSortL bubbleSortL;
  MedianCalculatorL medianCalculatorL;

  // connectors
  inputList -> bubbleSortL.unsortedList;
  bubbleSortL.sortedList -> medianCalculatorL.sortedList;
  medianCalculatorL.r -> r;

  // define helper component
  component MedianCalculatorL {
    port sync in List<long> sortedList;
    port sync out double r;

    compute {
      if(sortedList != null && sortedList.size() >0) {
        int size = sortedList.size();
        if (size % 2 == 0) {
          // If even, average of two middle elements
          long mid1 = sortedList.get((size/2) - 1);
          long mid2 = sortedList.get(size / 2);
          double sum = mid1 + mid2;
          r = sum / 2;
        }
        else {
          // If odd, middle element
          int midIndex = size / 2;
          long value = sortedList.get(midIndex);
          r = value + 0.0; // Convert to double
        }
      }
    }
  }
}
