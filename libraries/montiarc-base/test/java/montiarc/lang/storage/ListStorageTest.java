/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ListStorageTest {

  @Test
  public void testAddFetchSize() {
    // init component and connect output ports to portobserver
    ListStorageComp<String> sut = new ListStorageCompBuilder<String>().setName("sut").build();
    PortObserver<StorageList<String>> listPortObserver = new PortObserver<>();
    sut.port_retrievedList().connect(listPortObserver);
    PortObserver<String> itemObserver = new PortObserver<>();
    sut.port_retrievedItem().connect(itemObserver);
    PortObserver<Integer> sizePortObserver = new PortObserver<>();
    sut.port_size().connect(sizePortObserver);
    
    // Add
    sut.port_add().receive(Message.of("Hello"));
    sut.port_add().receive(Message.of("World"));
    sut.port_add().receive(Message.of("!"));
    sut.port_fetchIndex().receive(Message.of(0));
    sut.port_fetchIndex().receive(Message.of(1));
    sut.port_fetchIndex().receive(Message.of(2));
    sut.port_retrieveAll().receive(Message.of(true));
    sut.runToCompletion();

    sut.port_getSize().receive(Message.of(true));
    sut.runToCompletion();

    List<String> observedItems = itemObserver.getObservedValues();
    List<StorageList<String>> observedLists = listPortObserver.getObservedValues();
    List<Integer> observedSize = sizePortObserver.getObservedValues();
    assertTrue(observedItems.size() == 3);
    assertTrue(observedLists.size() == 1);
    assertTrue(observedSize.get(0) == 3);
    assertTrue(observedItems.get(0).equals("Hello"));
    assertTrue(observedItems.get(1).equals("World"));
    assertTrue(observedItems.get(2).equals("!"));
    assertTrue(observedLists.get(0).list.equals(List.of("Hello", "World","!")));
  }
  
  @Test
  public void testRemove() {
    ListStorageComp<String> sut = new ListStorageCompBuilder<String>().setName("sut").build();
    PortObserver<StorageList<String>> listPortObserver = new PortObserver<>();
    sut.port_retrievedList().connect(listPortObserver);

    sut.port_add().receive(Message.of("Hello"));
    sut.port_add().receive(Message.of("World"));
    sut.port_add().receive(Message.of("!"));
    sut.runToCompletion();

    sut.port_removeIndex().receive(Message.of(2));
    sut.runToCompletion();

    sut.port_retrieveAll().receive(Message.of(true));
    sut.runToCompletion();
    
    List<StorageList<String>> observedLists = listPortObserver.getObservedValues();
    assertTrue(observedLists.size() == 1);
    assertTrue(observedLists.get(0).list.equals(List.of("Hello", "World")));
  }
}
