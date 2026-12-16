/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.lang.math.util.DRConverter;

/**
 * SinD computes the sine of an angle in degrees.
 * It uses firstly the DRConverter to convert degrees to radians.
 * It uses then the SinR component to compute the sine in radians.
 */
component SinD {
  port sync in double degrees;
  port sync out double r;

  // subcomponents
  SinR sinR;
  DRConverter drConverter;

  // connectors
  degrees -> drConverter.degrees;
  drConverter.radians -> sinR.radians;
  sinR.r -> r;
}
