package pro.vlprojects.semantic.design.add.law.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.operation.FoldLaw
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class FoldLawTests {

    @Test
    fun `an operation over operands folds them from left to right`() {
        assertDoesNotThrow { FoldLaw(BinaryOperation(Int::minus)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `an operation that folds its operands from the right breaks the law`() {
        val failure = assertThrows<AssertionError> { FoldLaw(rightFold).verify(samples = listOf(1, 2, 3)) }

        assertEquals("Fold is violated, [operands: [1, 1, 1], result: 1, expected: -1]", failure.message)
    }

    private val rightFold = object : BinaryOperation<Int> {
        override fun invoke(left: Int, right: Int) = left - right

        override fun over(operands: Iterable<Int>) = operands.reversed().reduce { result, operand -> operand - result }
    }
}
