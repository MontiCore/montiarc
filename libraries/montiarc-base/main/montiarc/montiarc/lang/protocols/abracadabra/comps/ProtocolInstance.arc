/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.PDU;

/**
 * This component represents the protocol instance of the Abracadabra protocol.
 * It contains a service unit and a protocol entity.
 * The service unit is responsible for sending and receiving data.
 * The protocol entity is responsible for handling the protocol logic.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param maxDelay The maximum count of ticks for Acknowledgment.
 * @param maxRetransmissionTimes The maximum number of retransmissions for a message.
 */
component ProtocolInstance<K,V>(int maxDelay, int maxRetransmissionTimes) {
  // ports for service unit
  port in K dataToSend;
  port in boolean disconnect;
  port out V dataReceived;
  // ports for protocol entity
  port in PDU<V> pduIn;
  port out PDU<K> pduOut;

  // subcomponents
  ServiceUnit<K,V> serviceUnit;
  ProtocolEntity<K,V> protocolEntity(maxDelay, maxRetransmissionTimes);

  // connectors
  dataToSend -> serviceUnit.dataToSend;
  serviceUnit.dataReceived -> dataReceived;
  disconnect -> serviceUnit.disconnect;
  serviceUnit.command -> protocolEntity.command;
  protocolEntity.response -> serviceUnit.response;
  pduIn -> protocolEntity.pduIn;
  protocolEntity.pduOut -> pduOut;
}
