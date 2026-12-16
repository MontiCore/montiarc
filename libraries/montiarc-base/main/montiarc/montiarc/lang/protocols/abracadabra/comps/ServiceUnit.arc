/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.abracadabra.comps;

import montiarc.lang.protocols.abracadabra.ServicePrimitive;
import montiarc.lang.protocols.abracadabra.SpType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
  * This component represents the service unit of the Abracadabra protocol.
  * It is responsible for sending and receiving data.
  * It handles the connection establishment, data transfer, and disconnection.
  *
  * @param <K> The type of the messages to send.
  * @param <V> The type of the received messages.
  */
component ServiceUnit<K,V> {
  port in ServicePrimitive<V> response;
  port in K dataToSend;
  port in boolean disconnect;
  port out ServicePrimitive<K> command;
  port out V dataReceived;

  List<K> dataBuffer = ArrayList.ArrayList();

  automaton {
    initial state Idle;
    state CrSent;
    state Sending;

    // Active Connection Establishment for sending data
    Idle -> CrSent dataToSend / {
      dataBuffer.add(dataToSend);
      ServicePrimitive<K> con_req = ServicePrimitive.ServicePrimitive();
      con_req.spType = SpType.CON_REQ;
      command = con_req;
    }

    // During the connection establishment, further received data to be send is buffered
    CrSent -> CrSent dataToSend / {
      dataBuffer.add(dataToSend);
    }

    // Connection established and is ready to send data when the connection confirmation is received
    CrSent -> Sending[response.spType == SpType.CON_CONF && response.data == null] response / {
      for(int i = 0; i < dataBuffer.size(); i++){
        ServicePrimitive<K> dt_req = ServicePrimitive.ServicePrimitive();
        dt_req.spType = SpType.DT_REQ;
        dt_req.data = Optional.of(dataBuffer.get(i));
        command = dt_req;
      }
      int size = dataBuffer.size();
      for(int i = 0; i < size; i++){
        dataBuffer.remove(0);
      }
    }

    // Define behavior during the connection
    // Forward received data
    Sending -> Sending [response.spType == SpType.DT_IND && response.data != null] response / {
      dataReceived = response.data.get();
    }

    // Send data if new data received
    Sending -> Sending dataToSend / {
      ServicePrimitive<K> dt_req = ServicePrimitive.ServicePrimitive();
      dt_req.spType = SpType.DT_REQ;
      dt_req.data = Optional.of(dataToSend);
      command = dt_req;
    }

    // Disconnection Phase
    Sending -> Idle [response.spType == SpType.DIS_IND && response.data == null] response / {
    }

    Sending -> Idle [disconnect] disconnect / {
      ServicePrimitive<K> dis_req = ServicePrimitive.ServicePrimitive();
      dis_req.spType = SpType.DIS_REQ;
      command = dis_req;
    }

    // Passive Connection Establishment
    Idle -> Sending [response.spType == SpType.CON_IND && response.data == null] response / {
      ServicePrimitive<K> con_rsp = ServicePrimitive.ServicePrimitive();
      con_rsp.spType = SpType.CON_RSP;
      command = con_rsp;
    }
  }
}
