package pro.vlprojects.semantic.design.add.law.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.operation.AssociativityLaw
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class AssociativityLawTests {

    @Test
    fun `the addition of integers is associative`() {
        assertDoesNotThrow { AssociativityLaw(BinaryOperation(Int::plus)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `the addition of doubles breaks associativity by rounding`() {
        val failure = assertThrows<AssertionError> {
            AssociativityLaw(BinaryOperation(Double::plus)).verify(samples = listOf(0.1, 0.2, 0.3))
        }

        assertEquals(
            "Associativity is violated, [a: 0.1, b: 0.2, c: 0.3, left: 0.6000000000000001, right: 0.6]",
            failure.message,
        )
    }

    @Test
    fun `the subtraction of integers is not associative`() {
        assertThrows<AssertionError> { AssociativityLaw(BinaryOperation(Int::minus)).verify(samples = listOf(1, 2)) }
    }

    @Test
    fun `a law requires at least one sample`() {
        assertThrows<IllegalArgumentException> { AssociativityLaw(BinaryOperation(Int::plus)).verify(emptyList()) }
    }
}
