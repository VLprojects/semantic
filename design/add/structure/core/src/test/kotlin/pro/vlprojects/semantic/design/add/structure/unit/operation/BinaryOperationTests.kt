package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class BinaryOperationTests {

    @Test
    fun `an operation over two operands performs it`() {
        assertEquals(2, subtraction.over(5, 3))
        assertEquals(2, subtraction(5, 3))
    }

    @Test
    fun `an operation over one operand gives it`() {
        assertEquals(5, subtraction.over(5))
    }

    @Test
    fun `an operation over many operands performs it from left to right`() {
        assertEquals(4, subtraction.over(10, 3, 2, 1))
    }

    @Test
    fun `an operation over no listed operands is rejected`() {
        assertThrows<IllegalArgumentException> { subtraction.over() }
    }

    @Test
    fun `an operation over operands performs it from left to right`() {
        assertEquals(-4, subtraction.over(listOf(5, 3, 6)))
    }

    @Test
    fun `an operation over one of operands gives it`() {
        assertEquals(5, subtraction.over(listOf(5)))
    }

    @Test
    fun `an operation over no operands in a collection is rejected`() {
        assertThrows<IllegalArgumentException> { subtraction.over(emptyList()) }
    }

    @Test
    fun `an operation over operands that iterate once performs it`() {
        val iterator = listOf(10, 3, 2).iterator()

        assertEquals(5, subtraction.over(Iterable { iterator }))
    }

    @Test
    fun `an operation repeated once equals the operation over the operand and itself`() {
        assertEquals(subtraction.over(5, 5), subtraction.repeat(times = 1).over(5))
    }

    @Test
    fun `an operation without associativity is repeated from left to right`() {
        assertEquals(-5, subtraction.repeat(times = 2).over(5))
        assertEquals(-10, subtraction.repeat(times = 3).over(5))
    }

    @Test
    fun `a repetition fewer than once is rejected before an operand is given`() {
        assertThrows<IllegalArgumentException> { subtraction.repeat(times = 0) }
    }

    private val subtraction = BinaryOperation<Int>(Int::minus)
}
