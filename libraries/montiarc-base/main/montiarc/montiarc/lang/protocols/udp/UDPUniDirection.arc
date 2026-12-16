/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.udp;

import montiarc.lang.protocols.ip.MediumIP;

/**
  * UDP component
  * This component is a wrapper for the MediumIP component.
  * It provides a UDP-like interface for sending and receiving messages.
  * The messages are sent over the MediumIP component, which simulates a network with loss and latency.
  *
  * @param <T> The type of the messages
  */
component UDPUniDirection<T>(int lossrate, int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2) {
  port in T input;
  port out T output;

  // subcomponents
  MediumIP<T, T> mediumIP(latencyChannel1, capacityChannel1, latencyChannel2, capacityChannel2, lossrate);
  DummyInput<T> dummyInput;
  DummyOutput<T> dummyOutput;

  // connectors
  input -> mediumIP.inputA;
  dummyOutput.output -> mediumIP.inputB;
  mediumIP.outputA -> output;
  mediumIP.outputB -> dummyInput.input;

  component DummyOutput<T> {
    port out T output;
  }

  component DummyInput<T> {
    port in T input;
  }
}
