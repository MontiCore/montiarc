/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang;

/**
 * This component stores the most recently received value and emits it in
 * every time slice, converting an event stream into a synchronous stream.
 * Until the first value is received, the component emits the initial value.
 * Unlike ToSyncLastIn, the stored value is kept across time slices
 * rather than being reset when no new value arrives.
 */
component Buffer<T>(T initialValue) {

  port in  T set;
  port sync out T value;

  T store = initialValue;

  automaton {
    initial state S;

    S -> S / {
      value = store;
    }
    S -> S set / {
      store = set;
    }
  }
}
