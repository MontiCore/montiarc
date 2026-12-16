/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.newreno.comps.ProtocolInstance;
import montiarc.lang.protocols.ip.MediumIP;

/**
 * This component represents the New Reno protocol.
 * It contains two protocol instances and a medium.
 * The protocol instances are responsible for sending and receiving data.
 * The medium is responsible for simulating the network conditions.
 *
 * @param <K> The type of the messages in direction A.
 * @param <V> The type of the messages in direction B.
 * @param lossrate The packet loss rate in percent.
 * @param initSsthresh The initial slow start threshold value.
 * @param rwndA The receiver window size of instance A.
 * @param rwndB The receiver window size of instance B.
 * @param rtt The round trip time in ticks.
 * @param latencyChannel1 The latency of channel 1 in ticks.
 * @param capacityChannel1 The capacity of channel 1, i.e., the number of messages it can hold.
 * @param latencyChannel2 The latency of channel 2 in ticks.
 * @param capacityChannel2 The capacity of channel 2, i.e., the number of messages it can hold.
 */
component TCPNewReno<K, V>(int lossrate, int initSsthresh, int rwndA, int rwndB, int rtt, int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2) {
  port in K inputA;
  port in V inputB;
  port in boolean disconnectA;
  port in boolean disconnectB;
  port out V outputA;
  port out K outputB;

  // subcomponents
  ProtocolInstance<K, V> protocolInstanceA(initSsthresh, rwndA, rtt);
  ProtocolInstance<V, K> protocolInstanceB(initSsthresh, rwndB, rtt);
  MediumIP<PDU<K>, PDU<V>> medium(latencyChannel1, capacityChannel1, latencyChannel2, capacityChannel2, lossrate);

  // connectors
  inputA -> protocolInstanceA.dataToSend;
  inputB -> protocolInstanceB.dataToSend;
  disconnectA -> protocolInstanceA.disconnect;
  disconnectB -> protocolInstanceB.disconnect;
  protocolInstanceA.dataReceived -> outputA;
  protocolInstanceB.dataReceived -> outputB;
  protocolInstanceA.pduOut -> medium.inputA;
  protocolInstanceB.pduOut -> medium.inputB;
  medium.outputA -> protocolInstanceB.pduIn;
  medium.outputB -> protocolInstanceA.pduIn;
}
