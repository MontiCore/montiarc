/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.median;

import montiarc.lang.math.util.BubbleSortD;
import java.util.List;

/**
 * This component computes the median of a list of double values.
 * It takes a list of double values as input and returns the median as output.
 */
component MedianD {
  port sync in List<double> inputList;
  port sync out double r;

  // subcomponents
  BubbleSortD bubbleSortD;
  MedianCalculatorD medianCalculatorD;

  // connectors
  inputList -> bubbleSortD.unsortedList;
  bubbleSortD.sortedList -> medianCalculatorD.sortedList;
  medianCalculatorD.r -> r;

  // define helper component
  component MedianCalculatorD {
    port sync in List<double> sortedList;
    port sync out double r;

    compute {
      if(sortedList != null && sortedList.size() >0) {
        int size = sortedList.size();
        if (size % 2 == 0) {
          // If even, average of two middle elements
          double mid1 = sortedList.get((size/2) - 1);
          double mid2 = sortedList.get(size / 2);
          double sum = mid1 + mid2;
          r = sum / 2;
        }
        else {
          // If odd, middle element
          int midIndex = size / 2;
          r = sortedList.get(midIndex);
        }
      }
    }
  }
}
