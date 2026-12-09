/* (c) https://github.com/MontiCore/monticore */
package building.simulation;

import montiarc.rte.component.SimComponent;
import montiarc.rte.deploy.MqttDeployment;
import org.eclipse.paho.client.mqttv3.MqttException;

import java.util.ArrayDeque;
import java.util.Deque;

public class Deploy extends MqttDeployment<DeploySimulationComp> {

  public static void main(String[] args) {
    // Simulate 10min every second = 600x realtime
    new DeployDeploySimulation(new Deploy()).deploy(new String[]{
      "--simulationTickLength", "1000",
      "--simulatedTickLength", "600000"
    });
  }

  @Override
  protected void setupMqttConnections(DeploySimulationComp component) throws MqttException {
    Deque<SimComponent> deque =  new ArrayDeque<>();
    deque.add((DeploySimulationCompImpl) component);
    while (!deque.isEmpty()) {
      SimComponent comp = deque.poll();
      comp.getAllOutPorts().forEach(outPort -> {
        outPort.connect(new montiarc.rte.deploy.mqtt.MqttOutPort<>(mqtt,
          outPort.getQualifiedName().replace(".", "/"), deSerializer));
      });
      deque.addAll(comp.getAllSubcomponents());
    }
  }
}
