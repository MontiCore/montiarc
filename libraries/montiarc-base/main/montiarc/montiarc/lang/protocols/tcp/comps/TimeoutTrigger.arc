/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.protocols.tcp.comps;

import montiarc.lang.protocols.tcp.SentData;
import montiarc.lang.logic.gate.ConstTrue;
import java.util.ArrayList;
import java.util.List;

/**
 * This component represents a timeout trigger for the New Reno protocol.
 * It triggers a timeout event after a certain delay.
 *
 * @param rtt The round trip time in ticks.
 */
component TimeoutTrigger(int rtt) {
  port in int sentSeq;
  port in int ackedSeqNum;
  port out int timeoutSeq;

  // subcomponents
  TimeoutTriggerController controller(rtt);
  ConstTrue signalSender(0);

  // connectors
  signalSender.q -> controller.tickSignal;
  sentSeq -> controller.sentSeq;
  controller.timeoutSeq -> timeoutSeq;
  ackedSeqNum -> controller.ackedSeqNum;

  // define helper components
  component TimeoutTriggerController(int rtt) {
    port in int sentSeq;
    port in int ackedSeqNum;
    port in boolean tickSignal;
    port out int timeoutSeq;

    List<SentData> buffer = ArrayList.ArrayList();

    automaton {
      initial state S;

      S -> S tickSignal / {
        // check if the buffer is not empty
        if(buffer.size() > 0) {
          // increase the tick count of each item in the buffer
          int size = buffer.size();
          for(int i = 0; i < size; i++) {
            SentData item = buffer.get(i);
            item.tickCount = item.tickCount + 1;
          }
          // check if the tick count of each item is greater than the rtt
          List<SentData> tmpBuffer = ArrayList.ArrayList();
          for(int i = 0; i < size; i++) {
            SentData item = buffer.get(i);
            if(item.tickCount > rtt) {
              timeoutSeq = item.seq;
            }
            else {
              tmpBuffer.add(item);
            }
          }
          buffer = tmpBuffer;
        }
      }

      // add a new item to the buffer
      S -> S sentSeq / {
        SentData item = SentData.SentData();
        item.seq = sentSeq;
        item.tickCount = 0;
        buffer.add(item);
      }

      // remove items from the buffer that have been acknowledged
      S -> S ackedSeqNum / {
        int size = buffer.size();
        List<SentData> tmpBuffer = ArrayList.ArrayList();
        for(int i = 0; i < size; i++) {
          SentData item = buffer.get(i);
          if(item.seq > ackedSeqNum) {
            tmpBuffer.add(item);
          }
        }
        buffer = tmpBuffer;
      }
    }
  }
}
