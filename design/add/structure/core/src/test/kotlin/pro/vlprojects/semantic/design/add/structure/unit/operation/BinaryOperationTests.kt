package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class BinaryOperationTests {

    @Test
    fun `a binary operation is invoked as a function of two operands`() {
        assertEquals(1, subtraction(3, 2))
    }

    @Test
    fun `an operation over two operands performs it`() {
        assertEquals(1, subtraction.over(3, 2))
    }

    @Test
    fun `an operation repeated once is the operation over the value and itself`() {
        assertEquals(0, subtraction.over(5).repeat(times = 1))
    }

    @Test
    fun `an operation without associativity is repeated from left to right`() {
        assertEquals(-5, subtraction.over(5).repeat(times = 2))
        assertEquals(-10, subtraction.over(5).repeat(times = 3))
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        assertThrows<IllegalArgumentException> { subtraction.over(5).repeat(times = 0) }
    }

    private val subtraction = BinaryOperation<Int> { left, right -> left - right }
}
