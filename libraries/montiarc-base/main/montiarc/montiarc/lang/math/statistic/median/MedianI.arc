/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.median;

import montiarc.lang.math.util.BubbleSortI;
import java.util.List;

/**
 * This component computes the median of a list of integer values.
 * It takes a list of integer values as input and returns the median as output.
 */
component MedianI {
  port sync in List<int> inputList;
  port sync out double r;

  // subcomponents
  BubbleSortI bubbleSortI;
  MedianCalculatorI medianCalculatorI;

  // connectors
  inputList -> bubbleSortI.unsortedList;
  bubbleSortI.sortedList -> medianCalculatorI.sortedList;
  medianCalculatorI.r -> r;

  // define helper component
  component MedianCalculatorI {
    port sync in List<int> sortedList;
    port sync out double r;

    compute{
      if(sortedList != null && sortedList.size() >0) {
        int size = sortedList.size();
        if (size % 2 == 0) {
          // If even, average of two middle elements
          int mid1 = sortedList.get((size/2) - 1);
          int mid2 = sortedList.get(size / 2);
          double sum = mid1 + mid2;
          r = sum / 2;
        }
        else {
          // If odd, middle element
          int midIndex = size / 2;
          int value = sortedList.get(midIndex);
          r = value + 0.0; // Convert to double
        }
      }
    }
  }
}
