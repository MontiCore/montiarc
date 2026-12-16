/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.arithmeticmean;

import java.util.List;

/**
 * This component computes the arithmetic mean of a list of integer values.
 * It takes a list of integer values as input and returns the mean as output.
 */
component ArithmeticMeanI {
  port sync in List<int> inputList;
  port sync out double r;

  compute {
    if(inputList != null && inputList.size() > 0) {
      double sum = 0;
      for (int i = 0; i < inputList.size(); i++) {
        sum += inputList.get(i);
      }
      r = sum / inputList.size();
    }
  }
}
