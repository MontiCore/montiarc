/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.reno.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.comps.ServiceUnit;

/**
 * This component represents the protocol instance of the Reno protocol.
 * It is responsible for sending and receiving data.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param initSsthresh The initial slow start threshold value.
 * @param rwnd The receiver window size.
 * @param rtt The round trip time in ticks.
 */
component ProtocolInstance<K, V>(int initSsthresh, int rwnd, int rtt) {
  port in K dataToSend;
  port in boolean disconnect;
  port in PDU<V> pduIn;
  port out V dataReceived;
  port out PDU<K> pduOut;

  ServiceUnit<K, V> serviceUnit;
  ProtocolEntity<K, V> protocolEntity(initSsthresh, rwnd, rtt);

  dataToSend -> serviceUnit.dataToSend;
  serviceUnit.dataReceived -> dataReceived;
  disconnect -> serviceUnit.disconnect;
  serviceUnit.command -> protocolEntity.command;
  protocolEntity.response -> serviceUnit.response;
  pduIn -> protocolEntity.pduIn;
  protocolEntity.pduOut -> pduOut;
}
