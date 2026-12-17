package pro.vlprojects.semantic.design.add.law.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.operation.CommutativityLaw
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation
import java.math.BigDecimal

class CommutativityLawTests {

    @Test
    fun `the addition of integers is commutative`() {
        assertDoesNotThrow { CommutativityLaw(BinaryOperation(Int::plus)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `the concatenation of strings is not commutative`() {
        val failure = assertThrows<AssertionError> {
            CommutativityLaw(BinaryOperation(String::plus)).verify(samples = listOf("a", "b"))
        }

        assertEquals("Commutativity is violated, [a: a, b: b, left: ab, right: ba]", failure.message)
    }

    @Test
    fun `results are equal by equals unless an equivalence is given`() {
        val samples = listOf(BigDecimal("1.0"), BigDecimal("1.00"))
        val first = BinaryOperation<BigDecimal> { left, _ -> left }

        assertThrows<AssertionError> { CommutativityLaw(first).verify(samples) }
        assertDoesNotThrow { CommutativityLaw(first) { left, right -> left.compareTo(right) == 0 }.verify(samples) }
    }
}
