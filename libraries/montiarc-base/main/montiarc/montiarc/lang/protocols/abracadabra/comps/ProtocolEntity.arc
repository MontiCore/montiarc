/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.logic.gate.ConstTrue;
import montiarc.lang.Delay;

/**
 * This component implements the protocol entity of the Abracadabra protocol.
 * It handles the sending and receiving of messages, as well as the timing
 * and retransmission of messages.
 *
 * @param <K> The type of the messages to send.
 * @param <V> The type of the received messages.
 * @param maxDelay The maximum count of ticks for Acknowledgment.
 * @param maxRetransmissionTimes The maximum number of retransmissions for a message.
 */
component ProtocolEntity<K, V>(int maxDelay, int maxRetransmissionTimes) {
  port in ServicePrimitive<K> command;
  port in PDU<V> pduIn;
  port out ServicePrimitive<V> response;
  port out PDU<K> pduOut;

  // subcomponents
  Delay<ServicePrimitive<V>> delay1;
  Delay<boolean> delay2;
  ConstTrue signalSender(0);
  ToggleTrigger trigger(maxDelay);
  SenderReceiver<K,V> senderReceiver(maxRetransmissionTimes);

  // connectors
  signalSender.q -> trigger.tickSignal;
  senderReceiver.startTimerSignal -> trigger.controlState;
  trigger.triggerEvent -> delay2.i;
  delay2.o -> senderReceiver.timerSignal;
  command -> senderReceiver.command;
  pduIn -> senderReceiver.pduIn;
  senderReceiver.response -> delay1.i;
  delay1.o -> response;
  senderReceiver.pduOut -> pduOut;
}
