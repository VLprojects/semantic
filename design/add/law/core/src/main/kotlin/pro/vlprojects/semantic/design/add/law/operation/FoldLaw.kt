package pro.vlprojects.semantic.design.add.law.operation

import pro.vlprojects.semantic.design.add.law.Law
import pro.vlprojects.semantic.design.add.law.assertHolds
import pro.vlprojects.semantic.design.add.law.forEachTriple
import pro.vlprojects.semantic.design.add.law.isEqual
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public class FoldLaw<A>(
    private val operation: BinaryOperation<A>,
    private val equivalence: (A, A) -> Boolean = ::isEqual,
) : Law<A> {

    override val name: String = "fold"

    override fun verify(samples: List<A>): Unit = samples.forEachTriple { a, b, c ->
        verify(operands = listOf(a), result = operation.over(a), expected = a)
        verify(operands = listOf(a, b), result = operation.over(a, b), expected = operation(a, b))

        val expected = operation(a, b).let { product -> operation(product, c) }

        verify(operands = listOf(a, b, c), result = operation.over(a, b, c), expected = expected)
        verify(operands = listOf(a, b, c), result = operation.over(listOf(a, b, c)), expected = expected)
    }

    private fun verify(operands: List<A>, result: A, expected: A) = assertHolds(equivalence(result, expected)) {
        "Fold is violated, [operands: $operands, result: $result, expected: $expected]"
    }
}
