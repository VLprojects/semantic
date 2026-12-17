package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.ring.CommutativeSemiring

class CommutativeSemiringTests {

    @Test
    fun `factors commute`() {
        assertEquals(naturals.multiplication.over(3L, 4L), naturals.multiplication.over(4L, 3L))
    }

    @Test
    fun `the square of a sum expands without subtraction`() {
        val sum = naturals.addition.over(3L, 4L)

        assertEquals(naturals.addition.over(9L, 12L, 12L, 16L), naturals.multiplication.over(sum, sum))
    }

    @Test
    fun `a product of a multiset gathers equal factors`() {
        var operations = 0
        val counting = counting { operations++ }

        assertEquals(248_832L, counting.multiplication.over(Multiset.of(2L to 10, 3L to 5)))
        assertTrue(operations <= 10)
    }

    @Test
    fun `a product of a multiset that holds zero takes no operation`() {
        var operations = 0
        val counting = counting { operations++ }

        assertEquals(0L, counting.multiplication.over(Multiset.of(2L to 10, 0L to 1, 3L to 5)))
        assertEquals(0, operations)
    }

    @Test
    fun `a product stops at the first zero and a power of zero takes no operation`() {
        var operations = 0
        val counting = counting { operations++ }

        assertEquals(0L, counting.multiplication.over(listOf(2L, 0L, 5L, 7L)))
        assertEquals(1, operations)

        operations = 0

        assertEquals(0L, counting.multiplication.repeat(times = 1_000_000).over(0L))
        assertEquals(0, operations)
    }

    private fun counting(count: () -> Unit) = CommutativeSemiring.of(
        addition = CommutativeMonoid.of(operation = Long::plus, neutral = 0L),
        multiplication = CommutativeMonoid.of(
            operation = { left: Long, right: Long ->
                count()
                left * right
            },
            neutral = 1L,
        ),
    )

    private val naturals = CommutativeSemiring.of(
        addition = CommutativeMonoid.of(operation = Long::plus, neutral = 0L),
        multiplication = CommutativeMonoid.of(operation = Long::times, neutral = 1L),
    )
}
