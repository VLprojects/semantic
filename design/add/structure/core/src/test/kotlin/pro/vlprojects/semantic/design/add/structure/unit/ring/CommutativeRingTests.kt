package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.CommutativeRing

class CommutativeRingTests {

    @Test
    fun `factors commute`() {
        assertEquals(integers.multiplication.over(3L, 4L), integers.multiplication.over(4L, 3L))
    }

    @Test
    fun `the square of a sum expands`() {
        val sum = integers.addition.over(3L, 4L)

        assertEquals(49L, integers.multiplication.over(sum, sum))
        assertEquals(integers.addition.over(9L, 24L, 16L), integers.multiplication.over(sum, sum))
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

    private fun counting(count: () -> Unit) = CommutativeRing.of(
        addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
        multiplication = CommutativeMonoid.of(
            operation = { left: Long, right: Long ->
                count()
                left * right
            },
            neutral = 1L,
        ),
    )

    private val integers = CommutativeRing.of(
        addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
        multiplication = CommutativeMonoid.of(operation = Long::times, neutral = 1L),
    )
}
