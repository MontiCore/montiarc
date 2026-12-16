/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.storage;

import montiarc.rte.msg.Message;
import montiarc.rte.port.PortObserver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapStorageTest {

  @Test
  public void testAdd() {
    // init component and connect ports
    MapStorageComp <String, String> sut = new MapStorageCompBuilder<String, String>().setName("sut").build();
    PortObserver<StorageSet<MapItem<String, String>>> mapPortObserver = new PortObserver<>();
    sut.port_retrievedMap().connect(mapPortObserver);
    PortObserver<Integer> sizePortObserver = new PortObserver<>();
    sut.port_size().connect(sizePortObserver);

    // Create MapItems
    MapItem<String, String> item1 = new MapItem();
    item1.key = "key1";
    item1.value = "value1";
    MapItem<String, String> item2 = new MapItem();
    item2.key = "key2";
    item2.value = "value2";
    MapItem<String, String> item3 = new MapItem();
    item3.key = "key3";
    item3.value = "value3";
    MapItem<String, String> item4 = new MapItem();
    item4.key = "key3";
    item4.value = "value4";
    
    // Add items to the map
    sut.port_addItem().receive(Message.of(item1));
    sut.port_addItem().receive(Message.of(item2));
    sut.port_addItem().receive(Message.of(item3));
    sut.port_addItem().receive(Message.of(item4));
    sut.runToCompletion();
    
    // check if the items are added to the map
    sut.port_getSize().receive(Message.of(true));
    sut.port_retrieveAll().receive(Message.of(true));
    sut.runToCompletion();
    
    // Get observed values from the ports
    StorageSet<MapItem<String, String>> observedMap = mapPortObserver.getObservedValues().get(0);
    int observedSize = sizePortObserver.getObservedValues().get(0);
    Set<String> keys = new HashSet<>();
    Set<String> values = new HashSet<>();
    for (MapItem<String, String> item : observedMap.set) {
      keys.add(item.key);
      values.add(item.value);
    }
    
    Assertions.assertEquals(3, observedSize);
    Assertions.assertTrue(keys.contains("key1"));
    Assertions.assertTrue(keys.contains("key2"));
    Assertions.assertTrue(keys.contains("key3"));
    Assertions.assertTrue(values.contains("value1"));
    Assertions.assertTrue(values.contains("value2"));
    Assertions.assertTrue(values.contains("value4"));
    Assertions.assertFalse(values.contains("value3"));
  }
  
  @Test
  public void testRemove(){
    // init component and connect ports
    MapStorageComp <String, String> sut = new MapStorageCompBuilder<String, String>().setName("sut").build();
    PortObserver<StorageSet<MapItem<String, String>>> mapPortObserver = new PortObserver<>();
    sut.port_retrievedMap().connect(mapPortObserver);
    PortObserver<Integer> sizePortObserver = new PortObserver<>();
    sut.port_size().connect(sizePortObserver);

    // Create MapItems
    MapItem<String, String> item1 = new MapItem();
    item1.key = "key1";
    item1.value = "value1";
    MapItem<String, String> item2 = new MapItem();
    item2.key = "key2";
    item2.value = "value2";
    MapItem<String, String> item3 = new MapItem();
    item3.key = "key3";
    item3.value = "value3";
    
    // Add items to the map
    sut.port_addItem().receive(Message.of(item1));
    sut.port_addItem().receive(Message.of(item2));
    sut.port_addItem().receive(Message.of(item3));
    sut.runToCompletion();
    // Remove item from the map
    sut.port_removeItem().receive(Message.of("key2"));
    sut.port_removeItem().receive(Message.of("key4"));
    sut.runToCompletion();
    
    // check if the items are added to the map
    sut.port_getSize().receive(Message.of(true));
    sut.port_retrieveAll().receive(Message.of(true));
    sut.runToCompletion();
    
    // Get observed values from the ports
    StorageSet<MapItem<String, String>> observedMap = mapPortObserver.getObservedValues().get(0);
    int observedSize = sizePortObserver.getObservedValues().get(0);
    Set<String> keys = new HashSet<>();
    Set<String> values = new HashSet<>();
    for (MapItem<String, String> item : observedMap.set) {
      keys.add(item.key);
      values.add(item.value);
    }
    
    Assertions.assertEquals(2, observedSize);
    Assertions.assertTrue(keys.contains("key1"));
    Assertions.assertTrue(keys.contains("key3"));
    Assertions.assertTrue(values.contains("value1"));
    Assertions.assertTrue(values.contains("value3"));
    Assertions.assertFalse(keys.contains("key2"));
    Assertions.assertFalse(values.contains("value2"));
  }
  
  @Test
  public void testRetrieve() {
    // init component and connect ports
    MapStorageComp <String, String> sut = new MapStorageCompBuilder<String, String>().setName("sut").build();
    PortObserver<MapItem<String,String>> retrieveItemPortObserver = new PortObserver<>();
    sut.port_retrievedItem().connect(retrieveItemPortObserver);

    // Create MapItems
    MapItem<String, String> item1 = new MapItem();
    item1.key = "key1";
    item1.value = "value1";
    MapItem<String, String> item2 = new MapItem();
    item2.key = "key2";
    item2.value = "value2";
    MapItem<String, String> item3 = new MapItem();
    item3.key = "key3";
    item3.value = "value3";
    
    // Add items to the map
    sut.port_addItem().receive(Message.of(item1));
    sut.port_addItem().receive(Message.of(item2));
    sut.port_addItem().receive(Message.of(item3));
    sut.runToCompletion();
    
    // Retrieve value from the map
    sut.port_retrieveItem().receive(Message.of("key0"));
    sut.port_retrieveItem().receive(Message.of("key2"));
    sut.runToCompletion();
    
    // Get observed values from the ports
    List<MapItem<String, String>> observedItems = retrieveItemPortObserver.getObservedValues();
    Assertions.assertEquals("value2", observedItems.get(0).value);
    Assertions.assertEquals(1, observedItems.size());
  }
}
