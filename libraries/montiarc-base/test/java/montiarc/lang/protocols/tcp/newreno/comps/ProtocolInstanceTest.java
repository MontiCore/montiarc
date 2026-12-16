/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.newreno.comps;

import montiarc.lang.protocols.tcp.PDU;
import montiarc.lang.protocols.tcp.PDUType;
import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProtocolInstanceTest {

  @Test
  public void testProtocolInstance() {
    ProtocolInstanceComp<String, String> sut =
        new ProtocolInstanceCompBuilder().set_param_initSsthresh(100).set_param_rwnd(100).set_param_rtt(15)
            .setName("sut").build();
    PortObserver<PDU<String>> port_pduOut = new PortObserver<>();
    sut.port_pduOut().connect(port_pduOut);
    PortObserver<String> port_dataOut = new PortObserver<>();
    sut.port_dataReceived().connect(port_dataOut);
    
    sut.port_dataToSend().receive(Message.of("String1 to send"));
    sut.port_dataToSend().receive(Message.of("String2 to send"));
    sut.port_dataToSend().receive(Message.of("String3 to send"));
    sut.port_dataToSend().receive(Message.of("String4 to send"));
    sut.port_dataToSend().receive(Message.of("String5 to send"));
    sut.run(10);

    PDU<String> pdu1 = new PDU<>();
    pdu1.pduType = PDUType.SYNACK;
    sut.port_pduIn().receive(Message.of(pdu1));
    sut.run(1);

    for (int i = 0; i < 5; i++) {
      sut.port_dataToSend().receive(Tick.get());
      sut.port_pduIn().receive(Tick.get());
      sut.port_disconnect().receive(Tick.get());
      PDU<String> pdu = new PDU<>();
      pdu.pduType = PDUType.ACK;
      pdu.seq = Optional.of(i+2);
      sut.port_pduIn().receive(Message.of(pdu));
      sut.run(1);
    }

    PDU<String> pdu2 = new PDU<>();
    pdu2.pduType = PDUType.DT;
    pdu2.seq = Optional.of(1);
    pdu2.data = Optional.of("String1 received");
    sut.port_pduIn().receive(Message.of(pdu2));
    sut.port_dataToSend().receive(Tick.get());
    sut.port_pduIn().receive(Tick.get());
    sut.port_disconnect().receive(Tick.get());
    sut.run(10);

    List<PDU<String>> observedPduOut = port_pduOut.getObservedValues();
    List<String> observedDataOut = port_dataOut.getObservedValues();
    assertEquals(8, observedPduOut.size());
    assertEquals(1, observedDataOut.size());
    assertEquals("String1 received", observedDataOut.get(0));
  }
}
