<!-- (c) https://github.com/MontiCore/monticore -->
# Components

All components of the standard library, grouped by package.
Components in `montiarc.lang` can be used directly, all others have to be imported, e.g., `import montiarc.lang.logic.gate.And;`.

Some naming conventions apply throughout the library:

- The suffixes `I`, `L`, and `D` denote variants for `int`, `long`, and `double` values.
  For trigonometric functions, `D` and `R` denote degrees and radians instead.
- Logic gates have the inputs `a` and `b` and the output `q`. Math components output their result at `r`.
- The output `of` signals an arithmetic overflow.

## montiarc.lang

Components for delaying, converting, and timing streams.

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`Delay<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/Delay.arc) | Delays all messages by one tick. | `T i` | `T o` |
| [`TSDelay<T>(T iv)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/TSDelay.arc) | Time-synchronous version of `Delay`. Emits `iv` in the first time slice. | `T i` | `T o` |
| [`Hold<T>(T initialValue)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/Hold.arc) | Stores the last received value and emits it in every time slice. Emits the initial value until the first value is received. | `T set` | `T value` |
| [`ToSyncFirstIn<T>(T fallback)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/ToSyncFirstIn.arc) | Converts an event stream into a synchronous stream by keeping only the first message of each time slice. Emits `fallback` if there is none. | `T i` | `T o` |
| [`ToSyncLastIn<T>(T fallback)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/ToSyncLastIn.arc) | Converts an event stream into a synchronous stream by keeping only the last message of each time slice. Emits `fallback` if there is none. | `T i` | `T o` |
| [`ConstTimer(Duration duration)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/ConstTimer.arc) | Sends a signal once the fixed duration has elapsed after being started. Starting a running timer has no effect. | `Signal start` | `Signal completed` |
| [`DynamicTimer`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/DynamicTimer.arc) | Sends a signal once the received duration has elapsed. Starting a running timer has no effect. | `Duration start` | `Signal completed` |

## montiarc.lang.logic

All logic components are time-synchronous.

### montiarc.lang.logic.gate

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`And`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/And.arc) | True if both inputs are true. | `boolean a`, `boolean b` | `boolean q` |
| [`Or`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Or.arc) | True if at least one input is true. | `boolean a`, `boolean b` | `boolean q` |
| [`Not`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Not.arc) | Negates the input. | `boolean a` | `boolean q` |
| [`Nand`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Nand.arc) | Negated `And`. | `boolean a`, `boolean b` | `boolean q` |
| [`Nor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Nor.arc) | Negated `Or`. | `boolean a`, `boolean b` | `boolean q` |
| [`Xor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Xor.arc) | True if the inputs differ. | `boolean a`, `boolean b` | `boolean q` |
| [`Xnor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Xnor.arc) | True if the inputs are equal (logical equivalence). | `boolean a`, `boolean b` | `boolean q` |
| [`Implication`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/Implication.arc) | True if `a` is false or `b` is true. | `boolean a`, `boolean b` | `boolean q` |
| [`ConstTrue(int delay)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/ConstTrue.arc) | Emits true every `delay + 1` ticks, i.e., in every tick for a delay of 0. Emits nothing for a negative delay. | – | `boolean q` |
| [`ConstFalse(int delay)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/gate/ConstFalse.arc) | Emits false every `delay + 1` ticks, i.e., in every tick for a delay of 0. Emits nothing for a negative delay. | – | `boolean q` |

### montiarc.lang.logic.univ

The same gates built from a single universal gate, with the same ports as in `montiarc.lang.logic.gate`.

| Package | Built from | Components |
| --- | --- | --- |
| `montiarc.lang.logic.univ.nand` | `Nand` | [`And`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/And.arc), [`Nor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/Nor.arc), [`Not`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/Not.arc), [`Or`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/Or.arc), [`Xnor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/Xnor.arc), [`Xor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nand/Xor.arc) |
| `montiarc.lang.logic.univ.nor` | `Nor` | [`And`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/And.arc), [`Nand`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/Nand.arc), [`Not`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/Not.arc), [`Or`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/Or.arc), [`Xnor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/Xnor.arc), [`Xor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/univ/nor/Xor.arc) |

### montiarc.lang.logic.circuit

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`HalfAdder`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/HalfAdder.arc) | Adds two bits. `ca` is the carry bit. | `boolean a`, `boolean b` | `boolean sum`, `boolean ca` |
| [`FullAdder`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/FullAdder.arc) | Adds two bits and the input carry bit `caIn`. `caOut` is the output carry bit. | `boolean a`, `boolean b`, `boolean caIn` | `boolean sum`, `boolean caOut` |
| [`HalfSubtractor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/HalfSubtractor.arc) | Subtracts bit `b` from bit `a`. `bo` is the borrow bit. | `boolean a`, `boolean b` | `boolean diff`, `boolean bo` |
| [`FullSubtractor`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/FullSubtractor.arc) | Subtracts bit `b` and the input borrow bit `boIn` from bit `a`. `boOut` is the output borrow bit. | `boolean a`, `boolean b`, `boolean boIn` | `boolean diff`, `boolean boOut` |
| [`Decoder2x4`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/Decoder2x4.arc) | Sets the output whose index is given by the binary number at the inputs. `a0` is the most significant bit. | `boolean a0, a1` | `boolean q0, q1, q2, q3` |
| [`Decoder3x8`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/Decoder3x8.arc) | Sets the output whose index is given by the binary number at the inputs. `a0` is the most significant bit. | `boolean a0, a1, a2` | `boolean q0, q1, q2, q3, q4, q5, q6, q7` |
| [`Encoder4x2`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/Encoder4x2.arc) | Outputs the index of the active input as a binary number. `q0` is the least significant bit. Expects exactly one active input. | `boolean a0, a1, a2, a3` | `boolean q0, q1` |
| [`Encoder8x3`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/Encoder8x3.arc) | Outputs the index of the active input as a binary number. `q0` is the least significant bit. Expects exactly one active input. | `boolean a0, a1, a2, a3, a4, a5, a6, a7` | `boolean q0, q1, q2` |
| [`Mux4x1`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/Mux4x1.arc) | Forwards the data input whose index is given by the selection bits. `s0` is the most significant bit. | `boolean i0, i1, i2, i3`, `boolean s0, s1` | `boolean o` |
| [`SRNandLatch`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/SRNandLatch.arc) | Set-reset latch built from `Nand` gates. The inputs are active when false. `q0` is the stored bit, `q1` its complement. | `boolean s`, `boolean r` | `boolean q0, q1` |
| [`SRNorLatch`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/logic/circuit/SRNorLatch.arc) | Set-reset latch built from `Nor` gates. The inputs are active when true. `q1` is the stored bit, `q0` its complement. | `boolean s`, `boolean r` | `boolean q0, q1` |

## montiarc.lang.math

All math components are time-synchronous.

### montiarc.lang.math.arithmetic

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`AddI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/AddI.arc) | Adds two `int` values. | `int a, b` | `int r`, `boolean of` |
| [`AddL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/AddL.arc) | Adds two `long` values. | `long a, b` | `long r`, `boolean of` |
| [`SubtractI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/SubtractI.arc) | Subtracts `b` from `a` for `int` values. | `int a, b` | `int r`, `boolean of` |
| [`SubtractL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/SubtractL.arc) | Subtracts `b` from `a` for `long` values. | `long a, b` | `long r`, `boolean of` |
| [`MultiplyI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MultiplyI.arc) | Multiplies two `int` values. | `int a, b` | `int r`, `boolean of` |
| [`MultiplyL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MultiplyL.arc) | Multiplies two `long` values. | `long a, b` | `long r`, `boolean of` |
| [`DivideI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/DivideI.arc) | Divides `a` by `b` for `int` values, rounding toward zero. | `int a, b` | `int r`, `boolean of` |
| [`DivideL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/DivideL.arc) | Divides `a` by `b` for `long` values, rounding toward zero. | `long a, b` | `long r`, `boolean of` |
| [`AbsI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/AbsI.arc) | Absolute value of a `int`. | `int a` | `int r`, `boolean of` |
| [`AbsL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/AbsL.arc) | Absolute value of a `long`. | `long a` | `long r`, `boolean of` |
| [`MinI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MinI.arc) | Minimum of two `int` values. | `int a, b` | `int r` |
| [`MinL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MinL.arc) | Minimum of two `long` values. | `long a, b` | `long r` |
| [`MaxI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MaxI.arc) | Maximum of two `int` values. | `int a, b` | `int r` |
| [`MaxL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/MaxL.arc) | Maximum of two `long` values. | `long a, b` | `long r` |
| [`Pow`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Pow.arc) | Raises `base` to the power of `exponent`. | `double exponent`, `double base` | `double r` |
| [`Sqrt`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Sqrt.arc) | Square root. For a negative input, there is no result and `negativeInput` is true. | `double a` | `double r`, `boolean negativeInput` |
| [`Log`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Log.arc) | Logarithm of `a` to the given base. There is no result and `invalidInput` is true, unless `a` is positive and the base is positive and not 1. | `double a`, `double base` | `double r`, `boolean invalidInput` |
| [`LogTen`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/LogTen.arc) | Logarithm to base 10. If the input is not positive, there is no result and `invalidInput` is true. | `double a` | `double r`, `boolean invalidInput` |
| [`Factorial`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Factorial.arc) | Factorial of `n`. Outputs -1 for negative inputs. | `int n` | `int r` |
| [`Fibonacci`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Fibonacci.arc) | The `n`-th Fibonacci number, starting with 0 for `n = 0`. Outputs -1 for negative inputs. | `int n` | `int r` |
| [`Random`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/arithmetic/Random.arc) | Random number from 0 (inclusive) to 1 (exclusive), if `generate` is true. | `boolean generate` | `double r` |

### montiarc.lang.math.statistic

There is no result for an empty list.

Each kind has its own package, e.g., `montiarc.lang.math.statistic.median.MedianI`.

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`ArithmeticMeanI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/arithmeticmean/ArithmeticMeanI.arc) | Arithmetic mean of a list of `int` values. | `List<int> inputList` | `double r` |
| [`ArithmeticMeanL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/arithmeticmean/ArithmeticMeanL.arc) | Arithmetic mean of a list of `long` values. | `List<long> inputList` | `double r` |
| [`ArithmeticMeanD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/arithmeticmean/ArithmeticMeanD.arc) | Arithmetic mean of a list of `double` values. | `List<double> inputList` | `double r` |
| [`MedianI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/median/MedianI.arc) | Median of a list of `int` values. For an even number of values, the mean of the two middle ones. | `List<int> inputList` | `double r` |
| [`MedianL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/median/MedianL.arc) | Median of a list of `long` values. For an even number of values, the mean of the two middle ones. | `List<long> inputList` | `double r` |
| [`MedianD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/median/MedianD.arc) | Median of a list of `double` values. For an even number of values, the mean of the two middle ones. | `List<double> inputList` | `double r` |
| [`VarianceI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/variance/VarianceI.arc) | Sample variance of a list of `int` values. Needs at least two values. | `List<int> inputList` | `double r` |
| [`VarianceL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/variance/VarianceL.arc) | Sample variance of a list of `long` values. Needs at least two values. | `List<long> inputList` | `double r` |
| [`VarianceD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/variance/VarianceD.arc) | Sample variance of a list of `double` values. Needs at least two values. | `List<double> inputList` | `double r` |
| [`StdDevI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/standarddeviation/StdDevI.arc) | Sample standard deviation of a list of `int` values. Needs at least two values. | `List<int> inputList` | `double r` |
| [`StdDevL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/standarddeviation/StdDevL.arc) | Sample standard deviation of a list of `long` values. Needs at least two values. | `List<long> inputList` | `double r` |
| [`StdDevD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/statistic/standarddeviation/StdDevD.arc) | Sample standard deviation of a list of `double` values. Needs at least two values. | `List<double> inputList` | `double r` |

### montiarc.lang.math.trigonometric

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`SinD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/SinD.arc) | Sine of an angle in degrees. | `double degrees` | `double r` |
| [`SinR`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/SinR.arc) | Sine of an angle in radians. | `double radians` | `double r` |
| [`CosD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/CosD.arc) | Cosine of an angle in degrees. | `double degrees` | `double r` |
| [`CosR`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/CosR.arc) | Cosine of an angle in radians. | `double radians` | `double r` |
| [`TanD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/TanD.arc) | Tangent of an angle in degrees. | `double degrees` | `double r` |
| [`TanR`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/trigonometric/TanR.arc) | Tangent of an angle in radians. | `double radians` | `double r` |

### montiarc.lang.math.util

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`BubbleSortI`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/util/BubbleSortI.arc) | Sorts a list of `int` values in ascending order. | `List<int> unsortedList` | `List<int> sortedList` |
| [`BubbleSortL`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/util/BubbleSortL.arc) | Sorts a list of `long` values in ascending order. | `List<long> unsortedList` | `List<long> sortedList` |
| [`BubbleSortD`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/util/BubbleSortD.arc) | Sorts a list of `double` values in ascending order. | `List<double> unsortedList` | `List<double> sortedList` |
| [`DRConverter`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/util/DRConverter.arc) | Converts degrees to radians. | `double degrees` | `double radians` |
| [`RDConverter`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/math/util/RDConverter.arc) | Converts radians to degrees. | `double radians` | `double degrees` |

## montiarc.lang.storage

Components that store several messages. The types of the messages, such as `MapItem` and `StorageList`, are in the same package.

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`FIFOQueue<T>(int capacity)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/FIFOQueue.arc) | First-in-first-out queue. If the queue is full, new messages are dropped and `isFull` is sent. Dequeuing from an empty queue sends `isEmpty`. | `T enqueue`, `boolean doDequeue` | `T dequeued`, `boolean isEmpty`, `boolean isFull` |
| [`CircularBuffer<T>(int size)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/CircularBuffer.arc) | Stores the last `size` messages, overwriting the oldest one when full. A command retrieves a single item by index or all items. | `T i`, `RetrieveCommand command` | `RetrieveResult<T> o` |
| [`DelayBuffer<T>(int delay, int bufferSize)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/DelayBuffer.arc) | Delays messages by at least `delay` ticks and holds at most `bufferSize` messages. Messages that are received while the buffer is full are dropped. | `T i` | `T o` |
| [`ListStorage<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/ListStorage.arc) | List of items that can be added, removed, and retrieved by index. | `T add`, `int fetchIndex`, `int removeIndex`, `boolean retrieveAll`, `boolean getSize` | `T retrievedItem`, `int size`, `StorageList<T> retrievedList` |
| [`SetStorage<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/SetStorage.arc) | Set of items without duplicates. `checkItem` tests whether an item is present. | `T addItem`, `T checkItem`, `T removeItem`, `boolean getSize`, `boolean retrieveAll`, `boolean clear` | `int size`, `boolean isItemPresent`, `StorageSet<T> retrievedSet` |
| [`MapStorage<K,V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/storage/MapStorage.arc) | Map from keys to values. Adding an item replaces an existing one with the same key. Retrieving an unknown key outputs `null`. | `MapItem<K,V> addItem`, `K retrieveItem`, `K removeItem`, `boolean getSize`, `boolean retrieveAll` | `MapItem<K,V> retrievedItem`, `int size`, `StorageSet<MapItem<K,V>> retrievedMap` |

## montiarc.lang.string

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`ToString`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/string/ToString.arc) | Converts the input to a string. | `Object i` | `String o` |
| [`CharAt(char dflt)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/string/CharAt.arc) | Outputs the character of the string at the given index, or `dflt` if the index is out of range. | `String string`, `int index` | `char letter` |

## montiarc.lang.protocols

Communication protocols between two sides, A and B, including a simulated medium.
The `UniDirection` variants only transmit data from A to B.

### Protocols

Messages from A to B enter at `inputA` and leave at `outputB`, messages from B to A enter at `inputB` and leave at `outputA`.
Except for UDP, a connection is closed via `disconnectA` or `disconnectB`.
The `UniDirection` variants have the ports `input`, `output`, and, except for UDP, `disconnect` instead.

All parameters are of type `int`:

| Parameter | Meaning |
| --- | --- |
| `lossrate` | Percentage of messages that get lost, from 0 to 100. |
| `maxDelayA`, `maxDelayB` | Number of ticks to wait for an acknowledgment before retransmitting. |
| `maxRetransmissionTimesA`, `maxRetransmissionTimesB` | Number of retransmissions before disconnecting. |
| `initSsthresh` | Initial slow start threshold. |
| `rwndA`, `rwndB` | Receiver window size. |
| `rtt` | Round trip time in ticks, after which a message counts as lost. |
| `latencyChannel1`, `latencyChannel2` | Latency of the channel in ticks. |
| `capacityChannel1`, `capacityChannel2` | Number of messages that the channel can hold. Further messages are dropped. |

| Component | Description | Parameters, in order |
| --- | --- | --- |
| [`AbracadabraProtocol<K, V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/AbracadabraProtocol.arc) | Reliable transmission that sends one message at a time and waits for its acknowledgment. | `lossrate`, `maxDelayA`, `maxRetransmissionTimesA`, `maxDelayB`, `maxRetransmissionTimesB` |
| [`AbracadabraProtocolUniDirection<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/AbracadabraProtocolUniDirection.arc) | Like `AbracadabraProtocol`, but only from A to B. | `lossrate`, `maxDelayA`, `maxRetransmissionTimesA` |
| [`TCPTahoe<K, V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/tahoe/TCPTahoe.arc) | TCP with Tahoe congestion control. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`TCPTahoeUniDirection<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/tahoe/TCPTahoeUniDirection.arc) | Like `TCPTahoe`, but only from A to B. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`TCPReno<K, V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/reno/TCPReno.arc) | TCP with Reno congestion control, i.e., with fast recovery. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`TCPRenoUniDirection<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/reno/TCPRenoUniDirection.arc) | Like `TCPReno`, but only from A to B. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`TCPNewReno<K, V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/newreno/TCPNewReno.arc) | TCP with New Reno congestion control, i.e., with improved fast recovery. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`TCPNewRenoUniDirection<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/newreno/TCPNewRenoUniDirection.arc) | Like `TCPNewReno`, but only from A to B. | `lossrate`, `initSsthresh`, `rwndA`, `rwndB`, `rtt`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`UDP<K, V>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/udp/UDP.arc) | Unreliable transmission. Messages may get lost or arrive in a different order. | `lossrate`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |
| [`UDPUniDirection<T>`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/udp/UDPUniDirection.arc) | Like `UDP`, but only from A to B. | `lossrate`, `latencyChannel1`, `capacityChannel1`, `latencyChannel2`, `capacityChannel2` |

### Media

| Component | Description | Inputs | Outputs |
| --- | --- | --- | --- |
| [`Medium<K,V>(int lossrate)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/Medium.arc) | Lossy medium that keeps the order of messages. | `K inputA`, `V inputB` | `K outputA`, `V outputB` |
| [`MediumIP<K, V>(int latencyChannel1, int capacityChannel1, int latencyChannel2, int capacityChannel2, int lossrate)`](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/ip/MediumIP.arc) | Lossy medium with two channels per direction. Each message randomly takes one of them, hence messages may be reordered. | `K inputA`, `V inputB` | `K outputA`, `V outputB` |

### Building Blocks

The protocols are composed of the following components, which can be used to build variants.
Each protocol has its own ones in the subpackage `comps`, except for those shared by all TCP variants in `montiarc.lang.protocols.tcp.comps`.

| Component | Description | Available for |
| --- | --- | --- |
| `ProtocolInstance` | One side of the protocol, consisting of a service unit and a protocol entity. | [Abracadabra](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/ProtocolInstance.arc), [TCP Tahoe](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/tahoe/comps/ProtocolInstance.arc), [TCP Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/reno/comps/ProtocolInstance.arc), [TCP New Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/newreno/comps/ProtocolInstance.arc) |
| `ServiceUnit` | Interface to the user. Establishes and closes the connection, and passes on the data. | [Abracadabra](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/ServiceUnit.arc), [TCP](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/comps/ServiceUnit.arc) |
| `ProtocolEntity` | Combines the sender and receiver with the timeout handling. | [Abracadabra](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/ProtocolEntity.arc), [TCP Tahoe](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/tahoe/comps/ProtocolEntity.arc), [TCP Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/reno/comps/ProtocolEntity.arc), [TCP New Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/newreno/comps/ProtocolEntity.arc) |
| `SenderReceiver` | Implements the protocol logic as an automaton. | [Abracadabra](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/SenderReceiver.arc), [TCP Tahoe](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/tahoe/comps/SenderReceiver.arc), [TCP Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/reno/comps/SenderReceiver.arc), [TCP New Reno](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/newreno/comps/SenderReceiver.arc) |
| `ToggleTrigger` | Triggers a timeout after `maxDelay` ticks, while activated. | [Abracadabra](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/abracadabra/comps/ToggleTrigger.arc) |
| `TimeoutTrigger` | Triggers a timeout for each sent message that is not acknowledged within `rtt` ticks. | [TCP](https://github.com/MontiCore/montiarc/blob/dev/libraries/montiarc-base/main/montiarc/montiarc/lang/protocols/tcp/comps/TimeoutTrigger.arc) |
