package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

class AssociativeOperationTests {

    @Test
    fun `an operation repeated once equals the operation over the operand and itself`() {
        assertEquals("abab", concatenation.repeat(times = 1).over("ab"))
    }

    @Test
    fun `a repetition keeps the order of a non-commutative operation`() {
        assertEquals("ababab", concatenation.repeat(times = 2).over("ab"))
    }

    @Test
    fun `a repetition equals the operation over one more copy of the operand`() {
        (1..20).forEach { times ->
            assertEquals("x".repeat(times + 1), concatenation.repeat(times).over("x"))
        }
    }

    @Test
    fun `a repetition takes a logarithmic number of operations`() {
        var operations = 0
        val counting = AssociativeOperation<Long> { left, right ->
            operations++
            left + right
        }

        assertEquals(3_000_003L, counting.repeat(times = 1_000_000).over(3L))
        assertTrue(operations <= 2 * 20)
    }

    @Test
    fun `a repetition makes no doubling past the highest bit`() {
        var operations = 0
        val counting = AssociativeOperation<Long> { left, right ->
            operations++
            left + right
        }

        assertEquals(6L, counting.repeat(times = 1).over(3L))
        assertEquals(1, operations)

        operations = 0

        assertEquals(120L, counting.repeat(times = 39).over(3L))
        assertEquals(9, operations)
    }

    @Test
    fun `a repetition is reused for other operands`() {
        val tripled = concatenation.repeat(times = 2)

        assertEquals(listOf("aaa", "bbb"), listOf("a", "b").map(tripled::over))
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        assertThrows<IllegalArgumentException> { concatenation.repeat(times = 0) }
    }

    private val concatenation = AssociativeOperation<String>(String::plus)
}
