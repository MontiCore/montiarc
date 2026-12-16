/* (c) https://github.com/MontiCore/monticore */
package building.controller;

import montiarc.lang.Simulation;
import java.lang.Math;

component PIDController(double kp = 8000, double ki = 0.5, double kd = 200000,
                        double minIntegral = -100, double maxIntegral = 100,
                        double minOutput = 0, double maxOutput = 100) {
  port sync in double setpoint, variable;
  port sync out double output;

  double integral = 0.0;
  double previousError = 0.0;

  compute {
    // dt in seconds
    double dt = Simulation.getTickLength().getInMilliseconds() / 1000.0;

    // --- Error Calculation ---
    double error = setpoint - variable;

    // --- Proportional Term (P) ---
    // The proportional term is the error multiplied by the proportional gain.
    // It provides an output that is proportional to the current error.
    double pTerm = kp * error;

    // --- Integral Term (I) ---
    // The integral term accumulates the error over time.
    // This term is responsible for eliminating steady-state error.
    integral += error * dt;
    // Apply integral clamping (anti-windup)
    integral = Math.max(minIntegral, Math.min(maxIntegral, integral));
    double iTerm = ki * integral;

    // --- Derivative Term (D) ---
    // The derivative term responds to the rate of change of the error.
    // It helps to dampen oscillations and predict future error.
    double derivative = 0.0;
    if (dt > 0) {
        derivative = (error - previousError) / dt;
    }
    double dTerm = kd * derivative;

    // --- Update State ---
    previousError = error;

    // --- Total Output ---
    output = Math.max(minOutput, Math.min(maxOutput, pTerm + iTerm + dTerm));
  }
}
