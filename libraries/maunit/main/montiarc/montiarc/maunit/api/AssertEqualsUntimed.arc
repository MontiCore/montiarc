/* (c) https://github.com/MontiCore/monticore */
package montiarc.maunit.api;

import montiarc.maunit.api.Assertions;
import java.util.Optional;

/**
 * Asserts that the received messages are equal to the expected ones, ignoring ticks.
 * Fails for additional messages. Missing messages are only detected if ticks is given.
 *
 * @param <T> The type of the messages.
 * @param expected The expected messages.
 * @param message The message to show if a received message differs from the expected one.
 * @param ticks If present, all expected messages must have been received within this number of ticks.
 *   Must not exceed the number of ticks the test runs for, otherwise it has no effect.
 */
component AssertEqualsUntimed<T>(UntimedStream<T> expected, String message = "", Optional<int> ticks = Optional.empty()) {
  port in T actual;

  UntimedStream<T> remaining = expected;
  int passedTicks = 0;

  automaton {
    initial state S;
    S -> S actual / {
      if (remaining.isEmpty()) Assertions.fail("Unexpected additional message received with value: " + actual);
      Assertions.assertTrue(remaining.first() == actual, message);
      remaining = remaining.dropFirst();
    }
    S -> S / {
      passedTicks++;
      if (ticks.isPresent() && passedTicks >= ticks.get() && !remaining.isEmpty()) {
        Assertions.fail("Not all messages received within " + ticks.get() + " ticks, missing: " + remaining);
      }
    }
  }
}
