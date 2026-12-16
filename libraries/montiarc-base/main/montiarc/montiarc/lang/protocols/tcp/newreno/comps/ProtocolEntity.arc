/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.ServicePrimitive;
import montiarc.lang.protocols.tcp.comps.TimeoutTrigger;
import montiarc.lang.Delay;

/**
 * This component represents the protocol entity of the New Reno protocol.
 * It contains a sender and receiver component, a timeout trigger, and a delay component.
 * The sender and receiver component is responsible for sending and receiving PDUs.
 * The timeout trigger is responsible for triggering a timeout event after a certain delay.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param initSsthresh The initial slow start threshold value.
 * @param rwnd The receiver window size.
 * @param rtt The round trip time in ticks.
 */
component ProtocolEntity<K, V>(int initSsthresh, int rwnd, int rtt) {
  port in ServicePrimitive<K> command;
  port in PDU<V> pduIn;
  port out ServicePrimitive<V> response;
  port out PDU<K> pduOut;

  Delay<ServicePrimitive<V>> delay1;
  Delay<int> delay2;
  TimeoutTrigger trigger(rtt);
  SenderReceiver<K, V> senderReceiver(initSsthresh, rwnd);

  senderReceiver.sentSeq -> trigger.sentSeq;
  senderReceiver.ackedSeqNum -> trigger.ackedSeqNum;
  trigger.timeoutSeq -> delay2.i;
  delay2.o -> senderReceiver.timeoutSignal;
  command -> senderReceiver.command;
  pduIn -> senderReceiver.pduIn;
  senderReceiver.response -> delay1.i;
  delay1.o -> response;
  senderReceiver.pduOut -> pduOut;
}
