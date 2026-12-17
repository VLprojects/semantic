package pro.vlprojects.semantic.design.add.law.operation

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachSample
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public class RepetitionLaw<A>(
    private val operation: BinaryOperation<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "repetition"

    override fun verify(samples: List<A>): Unit = samples.forEachSample { a ->
        TIMES.forEach { times ->
            val result = operation.repeat(times).over(a)
            val expected = (1..times).fold(a) { product, _ -> operation(product, a) }

            assertHolds(equivalence(result, expected)) {
                "Repetition is violated, [a: $a, times: $times, result: $result, expected: $expected]"
            }
        }
    }

    private companion object {
        // Counts of up to four bits reach every branch of binary exponentiation
        private val TIMES = 1..8
    }
}
