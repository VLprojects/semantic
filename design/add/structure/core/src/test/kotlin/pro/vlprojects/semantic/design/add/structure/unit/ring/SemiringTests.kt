package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.ring.Semiring

class SemiringTests {

    @Test
    fun `a semiring built by the factory holds its addition and multiplication`() {
        assertEquals(5L, counting.addition.over(2L, 3L))
        assertEquals(6L, counting.multiplication.over(2L, 3L))
        assertEquals(0L, counting.addition.neutral)
        assertEquals(1L, counting.multiplication.neutral)
    }

    @Test
    fun `multiplication distributes over addition from both sides`() {
        assertEquals(
            counting.multiplication.over(2L, counting.addition.over(3L, 4L)),
            counting.addition.over(counting.multiplication.over(2L, 3L), counting.multiplication.over(2L, 4L)),
        )
        assertEquals(
            counting.multiplication.over(counting.addition.over(3L, 4L), 2L),
            counting.addition.over(counting.multiplication.over(3L, 2L), counting.multiplication.over(4L, 2L)),
        )
    }

    @Test
    fun `the zero of addition annihilates in multiplication`() {
        assertEquals(0L, counting.multiplication.over(counting.addition.neutral, 7L))
        assertEquals(0L, counting.multiplication.over(7L, counting.addition.neutral))
    }

    @Test
    fun `a boolean semiring tells whether any route is open`() {
        val open = listOf(listOf(true, false), listOf(true, true))
        val closed = listOf(listOf(true, false), listOf(false, true))

        assertTrue(reachability.addition.over(open.map(reachability.multiplication::over)))
        assertFalse(reachability.addition.over(closed.map(reachability.multiplication::over)))
    }

    @Test
    fun `a product stops at the first zero`() {
        var operations = 0
        val stopping = Semiring.of(
            addition = CommutativeMonoid.of(operation = Long::plus, neutral = 0L),
            multiplication = Monoid.of(
                operation = { left: Long, right: Long ->
                    operations++
                    left * right
                },
                neutral = 1L,
            ),
        )

        assertEquals(0L, stopping.multiplication.over(listOf(2L, 0L, 5L, 7L)))
        assertEquals(1, operations)
        assertEquals(70L, stopping.multiplication.over(listOf(2L, 5L, 7L)))
        assertEquals(1L, stopping.multiplication.over(emptyList()))
    }

    private val counting = Semiring.of(
        addition = CommutativeMonoid.of(operation = Long::plus, neutral = 0L),
        multiplication = Monoid.of(operation = Long::times, neutral = 1L),
    )

    private val reachability = Semiring.of(
        addition = CommutativeMonoid.of(operation = Boolean::or, neutral = false),
        multiplication = Monoid.of(operation = Boolean::and, neutral = true),
    )
}
