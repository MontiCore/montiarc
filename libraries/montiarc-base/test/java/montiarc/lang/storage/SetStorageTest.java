/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

public class SetStorageTest {

  @Test
  public void testAdd2() {
    SetStorageComp<String> sut = new SetStorageCompBuilder<String>().setName("sut").build();
    PortObserver<StorageSet<String>> setPortObserver = new PortObserver<>();
    PortObserver<Integer> sizePortObserver = new PortObserver<>();
    sut.port_retrievedSet().connect(setPortObserver);
    sut.port_size().connect(sizePortObserver);

    // Add elements
    sut.port_addItem().receive(Message.of("String0"));
    sut.port_addItem().receive(Message.of("String1"));
    sut.port_addItem().receive(Message.of("String2"));
    sut.runToCompletion();
    // get the set and set size
    sut.port_retrieveAll().receive(Message.of(true));
    sut.port_getSize().receive(Message.of(true));
    sut.runToCompletion();
    List<StorageSet<String>> observedSets = setPortObserver.getObservedValues();
    List<Integer> observedSize = sizePortObserver.getObservedValues();
    
    // Check if the expected messages were received
    Assertions.assertEquals(Set.of("String0", "String1", "String2"), observedSets.get(0).set);
    Assertions.assertEquals(3, observedSize.get(0));
  }

  @Test
  public void testRemove() {
    SetStorageComp<String> sut = new SetStorageCompBuilder<String>().setName("sut").build();
    PortObserver<StorageSet<String>> setPortObserver = new PortObserver<>();
    PortObserver<Integer> sizePortObserver = new PortObserver<>();
    sut.port_retrievedSet().connect(setPortObserver);
    sut.port_size().connect(sizePortObserver);

    // Add elements
    sut.port_addItem().receive(Message.of("String0"));
    sut.port_addItem().receive(Message.of("String1"));
    sut.port_addItem().receive(Message.of("String2"));
    sut.runToCompletion();
    
    // Remove element
    sut.port_removeItem().receive(Message.of("String1"));
    sut.runToCompletion();
    // get the set and set size
    sut.port_retrieveAll().receive(Message.of(true));
    sut.port_getSize().receive(Message.of(true));
    sut.runToCompletion();
    
    List<StorageSet<String>> observedSets = setPortObserver.getObservedValues();
    List<Integer> observedSize = sizePortObserver.getObservedValues();
    
    // Check if the expected messages were received
    Assertions.assertEquals(Set.of("String0", "String2"), observedSets.get(0).set);
    Assertions.assertEquals(2, observedSize.get(0));
  }

  @Test
  public void testCheckItem() {
    SetStorageComp<String> sut = new SetStorageCompBuilder<String>().setName("sut").build();
    PortObserver<Boolean> containsPortObserver = new PortObserver<>();
    sut.port_isItemPresent().connect(containsPortObserver);

    // Add elements
    sut.port_addItem().receive(Message.of("String0"));
    sut.port_addItem().receive(Message.of("String1"));
    sut.port_addItem().receive(Message.of("String2"));
    sut.runToCompletion();
    // Check if the set contains the element
    sut.port_checkItem().receive(Message.of("String1"));
    sut.port_checkItem().receive(Message.of("MontiArc"));
    sut.runToCompletion();
    List<Boolean> observedContains = containsPortObserver.getObservedValues();
    // Check if the expected messages were received
    Assertions.assertEquals(List.of(true, false), observedContains);
  }
}
