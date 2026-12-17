package pro.vlprojects.semantic.design.add.law.operation

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachPair
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public class CommutativityLaw<A>(
    private val operation: BinaryOperation<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "commutativity"

    override fun verify(samples: List<A>): Unit = samples.forEachPair { a, b ->
        val left = operation(a, b)
        val right = operation(b, a)

        assertHolds(equivalence(left, right)) {
            "Commutativity is violated, [a: $a, b: $b, left: $left, right: $right]"
        }
    }
}
