/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.circuit;

import montiarc.maunit.api.AssertEqualsSync;
import montiarc.maunit.api.EmitSync;

/**
 * Tests the complete truth table of a - b - boIn.
 */
<<test, ticks=8>>
component FullSubtractorTest {
  EmitSync<boolean> a(Sync<boolean><false, false, false, false, true, true, true, true>);
  EmitSync<boolean> b(Sync<boolean><false, false, true, true, false, false, true, true>);
  EmitSync<boolean> boIn(Sync<boolean><false, true, false, true, false, true, false, true>);
  FullSubtractor sut;
  AssertEqualsSync<boolean> diff(Sync<boolean><false, true, true, false, true, false, false, true>);
  AssertEqualsSync<boolean> boOut(Sync<boolean><false, true, true, true, false, false, false, true>);

  a.out -> sut.a;
  b.out -> sut.b;
  boIn.out -> sut.boIn;
  sut.diff -> diff.actual;
  sut.boOut -> boOut.actual;
}
