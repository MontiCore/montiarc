/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.udp;

import montiarc.lang.protocols.ip.MediumIP;

/**
 * UDP component
 * This component is a wrapper for the MediumIP component.
 * It provides a UDP-like interface for sending and receiving messages.
 * The messages are sent over the MediumIP component, which simulates a network with loss and latency.
 *
 * @param <K> The type of messages in Direction A
 * @param <V> The type of messages in Direction B
 */
component UDP<K, V>(int lossrate, int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2) {
  port in K inputA;
  port in V inputB;
  port out V outputA;
  port out K outputB;

  // subcomponents
  MediumIP<K, V> mediumIP(latencyChannel1, capacityChannel1, latencyChannel2, capacityChannel2, lossrate);
  // connectors
  inputA -> mediumIP.inputA;
  inputB -> mediumIP.inputB;

  mediumIP.outputA -> outputB;
  mediumIP.outputB -> outputA;
}
