/* (c) https://github.com/MontiCore/monticore */
package montiarc.maunit.api;

import java.util.Optional;

/**
 * The messages 1, 2, 3 are sent in the first and third time slice.
 */
<<test, ticks=5,
  expected=[
    Untimed<int><1, 2, 3>,    // in time
    Untimed<int><1, 2, 3>,    // in the last allowed time slice
    Untimed<int><1, 2, 3>,    // too late
    Untimed<int><1, 2, 3, 4>, // missing message
    Untimed<int><1, 2, 3, 4>, // missing message, not checked
    Untimed<int><1, 2>        // additional message
  ],
  within=[Optional.of(5), Optional.of(3), Optional.of(2), Optional.of(5), Optional.empty(), Optional.of(5)],
  exception=[null, null, java.lang.AssertionError.class, java.lang.AssertionError.class, null, java.lang.AssertionError.class]
>>
component AssertEqualsUntimedTicksTest(UntimedStream<int> expected, Optional<int> within) {
  EmitTimed<int> emitter(Event<int><1, 2, Tick, Tick, 3, Tick>);
  AssertEqualsUntimed<int> assertEquals(expected, "", within);

  emitter.out -> assertEquals.actual;
}
