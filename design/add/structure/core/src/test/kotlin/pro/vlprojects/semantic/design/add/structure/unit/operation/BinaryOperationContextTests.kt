package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation
import pro.vlprojects.semantic.design.add.structure.operation.over

class BinaryOperationContextTests {

    @Test
    fun `over two operands performs the operation in context`() {
        assertEquals(2, context(subtraction) { over(5, 3) })
    }

    @Test
    fun `over listed operands performs the operation in context from left to right`() {
        assertEquals(4, context(subtraction) { over(10, 3, 2, 1) })
    }

    @Test
    fun `over a collection performs the operation in context from left to right`() {
        assertEquals(-4, context(subtraction) { over(listOf(5, 3, 6)) })
    }

    @Test
    fun `over no operands is rejected for an operation without a neutral element`() {
        assertThrows<IllegalArgumentException> { context(subtraction) { over(emptyList<Int>()) } }
    }

    @Test
    fun `over no operands gives the neutral element of a monoid in context`() {
        assertEquals(0, context(addition) { over(emptyList<Int>()) })
    }

    @Test
    fun `a function with the operation as a context parameter passes it to over`() {
        assertEquals(15, context(addition) { triple(5) })
        assertEquals(-5, context(subtraction) { triple(5) })
    }

    @Test
    fun `over in with performs the operation of its receiver`() {
        assertEquals(8, with(addition) { over(5, 3) })
    }

    context(operation: BinaryOperation<Int>)
    private fun triple(operand: Int) = over(operand, operand, operand)

    private val subtraction = BinaryOperation<Int>(Int::minus)

    private val addition = Monoid.of(operation = Int::plus, neutral = 0)
}
