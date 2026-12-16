/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.lang.math.statistic.arithmeticmean.ArithmeticMeanI;
import java.util.List;

/**
 * This component computes the variance of a list of integer values.
 * It takes a list of integer values as input and returns the variance as output.
 * The variance is calculated by taking the average of the squared differences from the mean.
 */
component VarianceI {
  port sync in List<int> inputList;
  port sync out double r;

  // create subcomponents
  ArithmeticMeanI arithmeticMeanI;
  VarianceCalc varianceCalc;
  // connect subcomponents
  inputList -> arithmeticMeanI.inputList;
  inputList -> varianceCalc.inputList;
  arithmeticMeanI.r -> varianceCalc.mean;
  varianceCalc.r -> r;

  component VarianceCalc {
    port sync in List<int> inputList;
    port sync in double mean;
    port sync out double r;

    compute {
      if(inputList != null && inputList.size() >0) {
        double sum = 0;
        for (int i = 0; i < inputList.size(); i++) {
          double diff = inputList.get(i) - mean;
          sum += diff * diff;
        }
        r = sum / (inputList.size() - 1); // Sample variance
      }
    }
  }
}
