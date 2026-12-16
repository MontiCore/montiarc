/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.statistic.standarddeviation;

import montiarc.lang.math.statistic.variance.VarianceI;
import java.util.List;

/**
 * This component computes the standard deviation of a list of integer values.
 * It takes a list of integer values as input and returns the standard deviation as output.
 * The standard deviation is calculated by taking the square root of the variance.
 */
component StdDevI {
  port sync in List<int> inputList;
  port sync out double r;

  // subcomponents
  VarianceI varianceI;
  StdDevCalc stdDevCalc;

  // connect subcomponents
  inputList -> varianceI.inputList;
  inputList -> stdDevCalc.inputList;
  varianceI.r -> stdDevCalc.variance;
  stdDevCalc.r -> r;

  /* define helper component
   * There is no variance for an empty list, but an absent variance is read as 0.
   * Therefore, the list decides whether there is a result.
   */
  component StdDevCalc {
    port sync in List<int> inputList;
    port sync in double variance;
    port sync out double r;

    compute {
      if(inputList != null && inputList.size() > 0) {
        r = Math.sqrt(variance);
      }
    }
  }
}
