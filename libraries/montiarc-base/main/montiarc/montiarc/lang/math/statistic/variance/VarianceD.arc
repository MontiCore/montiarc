/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.lang.math.statistic.arithmeticmean.ArithmeticMeanD;
import java.util.List;

/**
 * This component computes the variance of a list of double values.
 * It takes a list of double values as input and returns the variance as output.
 * The variance is calculated by taking the average of the squared differences from the mean.
 */
component VarianceD {
  port sync in List<double> inputList;
  port sync out double r;

  // create subcomponents
  ArithmeticMeanD arithmeticMeanD;
  VarianceCalc varianceCalc;

  // connect subcomponents
  inputList -> arithmeticMeanD.inputList;
  inputList -> varianceCalc.inputList;
  arithmeticMeanD.r -> varianceCalc.mean;
  varianceCalc.r -> r;

  // define helper component
  component VarianceCalc {
    port sync in List<double> inputList;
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
