package pro.vlprojects.semantic.design.add.law.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.operation.IdempotencyLaw
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class IdempotencyLawTests {

    @Test
    fun `the maximum of integers is idempotent`() {
        assertDoesNotThrow { IdempotencyLaw(BinaryOperation<Int>(::maxOf)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `the addition of integers is not idempotent`() {
        val failure = assertThrows<AssertionError> {
            IdempotencyLaw(BinaryOperation(Int::plus)).verify(samples = listOf(0, 1))
        }

        assertEquals("Idempotency is violated, [a: 1, result: 2]", failure.message)
    }
}
