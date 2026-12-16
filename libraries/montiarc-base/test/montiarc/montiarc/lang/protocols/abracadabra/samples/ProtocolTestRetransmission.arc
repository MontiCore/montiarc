/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.samples;

import montiarc.lang.protocols.abracadabra.PDU;
import montiarc.lang.protocols.abracadabra.PDUType;
import montiarc.lang.protocols.abracadabra.comps.Medium;
import montiarc.lang.protocols.abracadabra.comps.ProtocolInstance;
import montiarc.maunit.api.AssertEqualsUntimed;
import montiarc.maunit.api.EmitTimed;
import java.util.Optional;

/**
 * Tests the retransmission between two protocol instances that communicate via a medium.
 * The medium here is assumed so that everything is lost.
 */
<<test, ticks=50>>
component ProtocolTestRetransmission(int ticks) {

  ProtocolInstance<int, int> protocolInstance1(2, 2);
  ProtocolInstance<int, int> protocolInstance2(2, 2);
  Medium<PDU<int>, PDU<int>> medium(100);

  EmitTimed<int> dataSender1(Event<int><1, 2, 3, 4, 5, Tick>);
  EmitTimed<int> dataSender2(Event<int><Tick>);
  EmitTimed<boolean> disconnect(Event<boolean><Tick>);

  PDUTypeOf<int> pduType1;

  AssertEqualsUntimed<int> assertData1(Untimed<int><>, ticks=Optional.of(ticks));
  AssertEqualsUntimed<int> assertData2(Untimed<int><>, ticks=Optional.of(ticks));
  // The initial request, two retransmissions, and the final disconnect
  AssertEqualsUntimed<PDUType> assertPDUs1(Untimed<PDUType><
    PDUType.CONNECTIONREQUEST,
    PDUType.CONNECTIONREQUEST,
    PDUType.CONNECTIONREQUEST,
    PDUType.DISCONNECTIONREQUEST
  >, ticks=Optional.of(ticks));

  dataSender1.out -> protocolInstance1.dataToSend;
  dataSender2.out -> protocolInstance2.dataToSend;
  disconnect.out -> protocolInstance1.disconnect, protocolInstance2.disconnect;

  protocolInstance1.pduOut -> medium.inputA, pduType1.pdu;
  protocolInstance2.pduOut -> medium.inputB;
  medium.outputA -> protocolInstance2.pduIn;
  medium.outputB -> protocolInstance1.pduIn;

  protocolInstance1.dataReceived -> assertData1.actual;
  protocolInstance2.dataReceived -> assertData2.actual;
  pduType1.type -> assertPDUs1.actual;
}
