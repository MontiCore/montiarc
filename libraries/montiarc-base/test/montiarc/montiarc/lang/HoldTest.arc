/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang;

import montiarc.maunit.api.AssertEqualsTimed;
import montiarc.maunit.api.EmitTimed;

/**
 * Emits the initial value first, then the last received value, also in time slices without a new value.
 */
<<test, ticks=4>>
component HoldTest {
  EmitTimed<int> emitter(Event<int><Tick, 1, 2, Tick, Tick, 3, Tick>);
  Hold<int> sut(0);
  AssertEqualsTimed<int> assertEquals(Event<int><0, Tick, 2, Tick, 2, Tick, 3, Tick>);

  emitter.out -> sut.set;
  sut.value -> assertEquals.actual;
}
