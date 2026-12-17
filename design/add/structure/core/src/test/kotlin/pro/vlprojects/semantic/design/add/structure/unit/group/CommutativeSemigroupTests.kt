package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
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

    private val addition = CommutativeSemigroup<Int>(Int::plus)
}
