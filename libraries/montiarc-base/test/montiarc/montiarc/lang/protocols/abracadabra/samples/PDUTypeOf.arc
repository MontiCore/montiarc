/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.samples;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.PDUType;

/**
 * Forwards the type of every received PDU.
 */
component PDUTypeOf<T> {
  port in PDU<T> pdu;
  port out PDUType type;

  automaton {
    initial state S;

    S -> S pdu / {
      type = pdu.pduType;
    }
  }
}
