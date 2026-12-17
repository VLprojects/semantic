package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.group.CommutativeSemigroup

class CommutativeSemigroupTests {

    @Test
    fun `a commutative semigroup performs its operation over operands`() {
        assertEquals(8, addition.over(5, 3))
        assertEquals(6, addition.over(listOf(1, 2, 3)))
    }

    @Test
    fun `a commutative semigroup repeats its operation as a semigroup does`() {
        var operations = 0
        val counting = CommutativeSemigroup<Long> { left, right ->
            operations++
            left + right
        }

        assertEquals(3_000_003L, counting.repeat(times = 1_000_000).over(3L))
        assertTrue(operations <= 2 * 20)
    }

    @Test
    fun `operands by multiplicities equal the operation over as many copies`() {
        assertEquals(addition.over(5, 5, 5, 2, 2), addition.over(mapOf(5 to 3, 2 to 2)))
    }

    @Test
    fun `an operand of multiplicity one is taken as it is`() {
        assertEquals(7, addition.over(mapOf(7 to 1)))
    }

    @Test
    fun `operands by multiplicities take a logarithmic number of operations`() {
        var operations = 0
        val counting = CommutativeSemigroup<Long> { left, right ->
            operations++
            left + right
        }

        assertEquals(50_000_597L, counting.over(mapOf(199L to 3, 50L to 1_000_000)))
        assertTrue(operations <= 2 * 20 + 2 * 2 + 1)
    }

    @Test
    fun `a multiplicity below one is rejected`() {
        assertThrows<IllegalArgumentException> { addition.over(mapOf(5 to 0)) }
    }

    @Test
    fun `no operands by multiplicities are rejected`() {
        assertThrows<IllegalArgumentException> { addition.over(emptyMap<Int, Int>()) }
    }

    private val addition = CommutativeSemigroup<Int>(Int::plus)
}
