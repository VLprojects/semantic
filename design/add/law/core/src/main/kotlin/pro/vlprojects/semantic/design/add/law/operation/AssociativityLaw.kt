package pro.vlprojects.semantic.design.add.law.operation

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachTriple
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public class AssociativityLaw<A>(
    private val operation: BinaryOperation<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "associativity"

    override fun verify(samples: List<A>): Unit = samples.forEachTriple { a, b, c ->
        val left = operation(a, b).let { product -> operation(product, c) }
        val right = operation(b, c).let { product -> operation(a, product) }

        assertHolds(equivalence(left, right)) {
            "Associativity is violated, [a: $a, b: $b, c: $c, left: $left, right: $right]"
        }
    }
}
