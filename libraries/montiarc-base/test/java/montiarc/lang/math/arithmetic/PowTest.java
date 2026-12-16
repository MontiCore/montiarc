/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.math.arithmetic;

import montiarc.rte.msg.Message;
import montiarc.rte.msg.Tick;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;
import java.util.List;


import static org.junit.jupiter.api.Assertions.assertTrue;

public class PowTest {

  @Test
  public void testPow() {
    PowComp powComp = new PowCompBuilder().setName("powComp").build();
    PortObserver<Double> port_output = new PortObserver<>();
    powComp.port_r().connect(port_output);

    powComp.port_base().receive(Message.of(2.0));
    powComp.port_exponent().receive(Message.of(3.0));
    powComp.port_base().receive(Tick.get());
    powComp.port_exponent().receive(Tick.get());
    powComp.port_base().receive(Message.of(2.0));
    powComp.port_exponent().receive(Message.of(2.0));
    powComp.port_base().receive(Tick.get());
    powComp.port_exponent().receive(Tick.get());
    powComp.port_base().receive(Message.of(2.0));
    powComp.port_exponent().receive(Message.of(2.5));
    powComp.port_base().receive(Tick.get());
    powComp.port_exponent().receive(Tick.get());
    powComp.run(3);

    List<Double> observedValues = port_output.getObservedValues();
    assertTrue(observedValues.size() == 3);
    assertTrue(observedValues.get(0).equals(8.0));
    assertTrue(observedValues.get(1).equals(4.0));
  }
}
