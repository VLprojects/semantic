package pro.vlprojects.semantic.design.add.law.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.operation.RepetitionLaw
import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation
import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation

class RepetitionLawTests {

    @Test
    fun `binary exponentiation of an associative operation repeats it`() {
        assertDoesNotThrow { RepetitionLaw(AssociativeOperation(Int::plus)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `binary exponentiation of an operation that is not associative breaks the law`() {
        val failure = assertThrows<AssertionError> {
            RepetitionLaw(AssociativeOperation(Int::minus)).verify(samples = listOf(1))
        }

        assertEquals("Repetition is violated, [a: 1, times: 2, result: 1, expected: -1]", failure.message)
    }

    @Test
    fun `a repetition of an operation that is not idempotent breaks the law`() {
        assertThrows<AssertionError> { RepetitionLaw(IdempotentOperation(Int::plus)).verify(samples = listOf(1)) }
    }

    @Test
    fun `an operation without laws repeats from left to right`() {
        assertDoesNotThrow { RepetitionLaw(BinaryOperation(Int::minus)).verify(samples = listOf(-5, 0, 1, 100)) }
    }
}
