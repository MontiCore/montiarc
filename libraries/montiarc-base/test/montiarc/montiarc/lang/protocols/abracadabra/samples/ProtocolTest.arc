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
 * Tests the data transmission between two protocol instances that communicate via a medium.
 * The medium here is assumed to be a perfect medium, meaning that no data is lost.
 */
<<test, ticks=50>>
component ProtocolTest(int ticks) {

  ProtocolInstance<int, String> protocolInstance1(5, 2);
  ProtocolInstance<String, int> protocolInstance2(5, 2);
  Medium<PDU<int>, PDU<String>> medium(0);

  EmitTimed<int> dataSender1(Event<int><1, 2, 3, 4, 5, Tick>);
  EmitTimed<String> dataSender2(Event<String><Tick>);
  EmitTimed<boolean> disconnect(Event<boolean><Tick>);

  PDUTypeOf<int> pduType1;

  AssertEqualsUntimed<String> assertData1(Untimed<String><>, ticks=Optional.of(ticks));
  AssertEqualsUntimed<int> assertData2(Untimed<int><1, 2, 3, 4, 5>, ticks=Optional.of(ticks));
  AssertEqualsUntimed<PDUType> assertPDUs1(Untimed<PDUType><
    PDUType.CONNECTIONREQUEST,
    PDUType.DATATRANSFER,
    PDUType.DATATRANSFER,
    PDUType.DATATRANSFER,
    PDUType.DATATRANSFER,
    PDUType.DATATRANSFER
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
