package pro.vlprojects.semantic.design.add.law.operation

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachSample
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public class IdempotencyLaw<A>(
    private val operation: BinaryOperation<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "idempotency"

    override fun verify(samples: List<A>): Unit = samples.forEachSample { a ->
        val result = operation(a, a)

        assertHolds(equivalence(result, a)) { "Idempotency is violated, [a: $a, result: $result]" }
    }
}
