/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.trigonometric;

import montiarc.lang.math.util.DRConverter;

/**
 * TanD computes the tangent of an angle in degrees.
 * It uses firstly the DRConverter to convert degrees to radians.
 * It uses then the TanR component to compute the tangent in radians.
 */
component TanD {
  port sync in double degrees;
  port sync out double r;

  // subcomponents
  TanR tanR;
  DRConverter drConverter;

  // connectors
  degrees -> drConverter.degrees;
  drConverter.radians -> tanR.radians;
  tanR.r -> r;
}
