/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.lang.math.util.DRConverter;

/**
 * CosD computes the cosine of an angle in degrees.
 * It uses firstly the DRConverter to convert degrees to radians.
 * It uses then the CosR component to compute the cosine in radians.
 */
component CosD {
  port sync in double degrees;
  port sync out double r;

  // subcomponents
  CosR cosR;
  DRConverter drConverter;

  // connectors
  degrees -> drConverter.degrees;
  drConverter.radians -> cosR.radians;
  cosR.r -> r;
}
