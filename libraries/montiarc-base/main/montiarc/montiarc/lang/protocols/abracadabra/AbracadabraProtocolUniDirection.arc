/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.comps.ProtocolInstance;
import montiarc.lang.protocols.abracadabra.comps.Medium;

/**
  * The AbracadabraProtocol component implements a reliable communication protocol
  * between two components using a medium with a specified loss rate and delay.
  * It consists of two protocol instances (A and B) that communicate through a medium.
  * This version of the protocol is uni-directional, meaning that it only sends data from A to B.
  * @param <T> The type of data sent from A to B.
  */
component AbracadabraProtocolUniDirection<T>(int lossrate, int maxDelayA, int maxRetransmissionTimesA) {
  port in T input;
  port in boolean disconnect;
  port out T output;

  // subcomponents
  ProtocolInstance<T, T> protocolInstanceA(maxDelayA, maxRetransmissionTimesA);
  ProtocolInstance<T, T> protocolInstanceB(maxDelayA, maxRetransmissionTimesA);
  Medium<PDU<T>, PDU<T>> medium(lossrate);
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
