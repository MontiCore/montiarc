/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.protocols.abracadabra.SpType;
import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ServiceUnitTest {

  @Test
  public void testServiceUnitValid() {
    ServiceUnitComp<String, String> sut = new ServiceUnitCompBuilder<String, String>().setName("sut").build();
    PortObserver<String> receivedDataObserver = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> receivedPrimitiveObserver = new PortObserver<>();
    sut.port_dataReceived().connect(receivedDataObserver);
    sut.port_command().connect(receivedPrimitiveObserver);

    sut.port_dataToSend().receive(Message.of("String1"));
    sut.port_dataToSend().receive(Message.of("String2"));
    sut.port_dataToSend().receive(Message.of("String3"));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_CONF;
    sut.port_response().receive(Message.of(servicePrimitive1));
    ServicePrimitive<String> servicePrimitive2 = new ServicePrimitive<>();
    servicePrimitive2.spType = SpType.DT_IND;
    servicePrimitive2.data = Optional.of("ReceivedData1");
    sut.port_response().receive(Message.of(servicePrimitive2));
    sut.port_dataToSend().receive(Message.of("String4"));
    sut.runToCompletion();

    sut.port_disconnect().receive(Message.of(true));
    sut.runToCompletion();
    
    List<String> observedData = receivedDataObserver.getObservedValues();
    List<ServicePrimitive<String>> observedPrimitives = receivedPrimitiveObserver.getObservedValues();
    assertEquals(1, observedData.size());
    assertEquals("ReceivedData1", observedData.get(0));
    assertEquals(6, observedPrimitives.size());
    assertEquals(SpType.CON_REQ, observedPrimitives.get(0).spType);
    assertEquals(null, observedPrimitives.get(0).data);
    assertEquals(SpType.DT_REQ, observedPrimitives.get(1).spType);
    assertEquals("String1", observedPrimitives.get(1).data.get());
    assertEquals(SpType.DT_REQ, observedPrimitives.get(2).spType);
    assertEquals("String2", observedPrimitives.get(2).data.get());
    assertEquals(SpType.DT_REQ, observedPrimitives.get(3).spType);
    assertEquals("String3", observedPrimitives.get(3).data.get());
    assertEquals(SpType.DT_REQ, observedPrimitives.get(4).spType);
    assertEquals("String4", observedPrimitives.get(4).data.get());
    assertEquals(SpType.DIS_REQ, observedPrimitives.get(5).spType);
    assertEquals(null, observedPrimitives.get(5).data);
  }

  // Test case for receiving a service primitive with present data which expected to be null
  @Test
  public void testServiceUnitInvalid1() {
    ServiceUnitComp<String, String> sut = new ServiceUnitCompBuilder<String, String>().setName("sut").build();
    PortObserver<String> receivedDataObserver = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> receivedPrimitiveObserver = new PortObserver<>();
    sut.port_dataReceived().connect(receivedDataObserver);
    sut.port_command().connect(receivedPrimitiveObserver);

    sut.port_dataToSend().receive(Message.of("String1"));
    sut.port_dataToSend().receive(Message.of("String2"));
    sut.port_dataToSend().receive(Message.of("String3"));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_CONF;
    servicePrimitive1.data = Optional.of("unexpectedData");
    sut.port_response().receive(Message.of(servicePrimitive1));
    sut.runToCompletion();
    
    List<String> observedData = receivedDataObserver.getObservedValues();
    List<ServicePrimitive<String>> observedPrimitives = receivedPrimitiveObserver.getObservedValues();
    assertEquals(0, observedData.size());
    assertEquals(1, observedPrimitives.size());
    assertEquals(SpType.CON_REQ, observedPrimitives.get(0).spType);
    assertEquals(null, observedPrimitives.get(0).data);
  }

  // Test case for receiving a service primitive with null data which expected to be present
  @Test
  public void testServiceUnitInvalid2() {
    ServiceUnitComp<String, String> sut = new ServiceUnitCompBuilder<String, String>().setName("sut").build();
    PortObserver<String> receivedDataObserver = new PortObserver<>();
    PortObserver<ServicePrimitive<String>> receivedPrimitiveObserver = new PortObserver<>();
    sut.port_dataReceived().connect(receivedDataObserver);
    sut.port_command().connect(receivedPrimitiveObserver);

    sut.port_dataToSend().receive(Message.of("String1"));
    sut.port_dataToSend().receive(Message.of("String2"));
    sut.port_dataToSend().receive(Message.of("String3"));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive1 = new ServicePrimitive<>();
    servicePrimitive1.spType = SpType.CON_CONF;
    sut.port_response().receive(Message.of(servicePrimitive1));
    sut.runToCompletion();

    ServicePrimitive<String> servicePrimitive2 = new ServicePrimitive<>();
    servicePrimitive2.spType = SpType.DT_IND;
    servicePrimitive2.data = null;
    sut.port_response().receive(Message.of(servicePrimitive2));
    sut.runToCompletion();
    
    List<String> observedData = receivedDataObserver.getObservedValues();
    assertEquals(0, observedData.size());
  }
}
