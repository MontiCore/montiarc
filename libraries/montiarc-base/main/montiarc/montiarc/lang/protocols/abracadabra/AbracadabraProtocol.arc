/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.comps.ProtocolInstance;
import montiarc.lang.protocols.abracadabra.comps.Medium;

/**
 * The AbracadabraProtocol component implements a reliable communication protocol
 * between two components using a medium with a specified loss rate and delay.
 * It consists of two protocol instances (A and B) that communicate through a medium.
 *
 * @param <K> The type of data sent from A to B.
 * @param <V> The type of data sent from B to A.
 * @param lossrate The loss rate of the medium, between 0 and 100.
 * @param maxDelayA The maximum delay for the A protocol instance.
 * @param maxRetransmissionTimesA The maximum number of retransmissions for the A protocol instance.
 * @param maxDelayB The maximum delay for the B protocol instance.
 * @param maxRetransmissionTimesB The maximum number of retransmissions for the B protocol instance.
 */
component AbracadabraProtocol<K, V>(int lossrate, int maxDelayA, int maxRetransmissionTimesA, int maxDelayB, int maxRetransmissionTimesB) {
  port in K inputA;
  port in V inputB;
  port in boolean disconnectA;
  port in boolean disconnectB;
  port out V outputA;
  port out K outputB;

  // subcomponents
  ProtocolInstance<K, V> protocolInstanceA(maxDelayA, maxRetransmissionTimesA);
  ProtocolInstance<V, K> protocolInstanceB(maxDelayB, maxRetransmissionTimesB);
  Medium<PDU<K>, PDU<V>> medium(lossrate);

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
