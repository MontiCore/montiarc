/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.variance;

import montiarc.lang.math.statistic.arithmeticmean.ArithmeticMeanL;
import java.util.List;

/**
 * This component computes the variance of a list of long values.
 * It takes a list of long values as input and returns the variance as output.
 * The variance is calculated by taking the average of the squared differences from the mean.
 */
component VarianceL {
  port sync in List<long> inputList;
  port sync out double r;

  // create subcomponents
  ArithmeticMeanL arithmeticMeanL;
  VarianceCalc varianceCalc;

  // connect subcomponents
  inputList -> arithmeticMeanL.inputList;
  inputList -> varianceCalc.inputList;
  arithmeticMeanL.r -> varianceCalc.mean;
  varianceCalc.r -> r;

  // define helper component
  component VarianceCalc {
    port sync in List<long> inputList;
    port sync in double mean;
    port sync out double r;

    compute {
      if(inputList != null && inputList.size() >0) {
        double sum = 0;
        for(int i = 0; i < inputList.size(); i++) {
          double diff = inputList.get(i) - mean;
          sum += diff * diff;
        }
        r = sum / (inputList.size() - 1); // Sample variance
      }
    }
  }
}
