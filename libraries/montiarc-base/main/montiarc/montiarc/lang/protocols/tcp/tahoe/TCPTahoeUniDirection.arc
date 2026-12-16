/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.tahoe;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.tahoe.comps.ProtocolInstance;
import montiarc.lang.protocols.ip.MediumIP;

/**
 * This component represents the Tahoe protocol with uni-directional communication.
 * It is responsible for sending and receiving PDUs.
 *
 * @param <T> The type of the messages
 * @param lossrate The packet loss rate in percent.
 * @param initSsthresh The initial slow start threshold value.
 * @param rwndA The receiver window size for A.
 * @param rwndB The receiver window size for B.
 * @param rtt The round trip time in ticks.
 * @param latencyChannel1 The latency of channel 1 in ticks.
 * @param capacityChannel1 The capacity of channel 1, i.e., the number of messages it can hold.
 * @param latencyChannel2 The latency of channel 2 in ticks.
 * @param capacityChannel2 The capacity of channel 2, i.e., the number of messages it can hold.
 */
component TCPTahoeUniDirection<T>(int lossrate, int initSsthresh, int rwndA, int rwndB, int rtt, int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2) {
  port in T input;
  port in boolean disconnect;
  port out T output;

  // subcomponents
  ProtocolInstance<T, T> protocolInstanceA(initSsthresh, rwndA, rtt);
  ProtocolInstance<T, T> protocolInstanceB(initSsthresh, rwndB, rtt);
  MediumIP<PDU<T>, PDU<T>> medium(latencyChannel1, capacityChannel1, latencyChannel2, capacityChannel2, lossrate);
  DummyInput<T> dummyInput;
  DummyOutput<T> dummyOutput;
  DummyOutput<boolean> dummyDisconnect;

  // connectors
  input -> protocolInstanceA.dataToSend;
  dummyOutput.output -> protocolInstanceB.dataToSend;
  disconnect -> protocolInstanceA.disconnect;
  dummyDisconnect.output -> protocolInstanceB.disconnect;

  protocolInstanceA.dataReceived -> dummyInput.input;
  protocolInstanceB.dataReceived -> output;

  protocolInstanceA.pduOut -> medium.inputA;
  protocolInstanceB.pduOut -> medium.inputB;
  medium.outputA -> protocolInstanceB.pduIn;
  medium.outputB -> protocolInstanceA.pduIn;

  component DummyOutput<T> {
    port out T output;
  }

  component DummyInput<T> {
    port in T input;
  }
}
