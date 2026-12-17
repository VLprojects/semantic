package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.Ring

class RingTests {

    @Test
    fun `a ring built by the factory holds its addition with the inverse and its multiplication`() {
        assertEquals(7L, integers.addition.over(3L, 4L))
        assertEquals(-3L, integers.addition.inverse.over(3L))
        assertEquals(12L, integers.multiplication.over(3L, 4L))
        assertEquals(1L, integers.multiplication.neutral)
    }

    @Test
    fun `a negated factor negates the product`() {
        val negation = integers.addition.inverse

        assertEquals(
            negation.over(integers.multiplication.over(3L, 4L)),
            integers.multiplication.over(negation.over(3L), 4L),
        )
        assertEquals(
            negation.over(integers.multiplication.over(3L, 4L)),
            integers.multiplication.over(3L, negation.over(4L)),
        )
    }

    @Test
    fun `two negated factors give the product`() {
        val negation = integers.addition.inverse

        assertEquals(12L, integers.multiplication.over(negation.over(3L), negation.over(4L)))
    }

    @Test
    fun `an equation of addition has the one solution by subtraction`() {
        val solution = integers.addition.over(10L, integers.addition.inverse.over(3L))

        assertEquals(10L, integers.addition.over(3L, solution))
    }

    @Test
    fun `a product stops at the first zero`() {
        var operations = 0
        val counting = Ring.of(
            addition = AbelianGroup.of(
                operation = Long::plus,
                neutral = 0L,
                inverse = UnaryOperation(Long::unaryMinus),
            ),
            multiplication = Monoid.of(
                operation = { left: Long, right: Long ->
                    operations++
                    left * right
                },
                neutral = 1L,
            ),
        )

        assertEquals(0L, counting.multiplication.over(listOf(2L, 0L, 5L, 7L)))
        assertEquals(1, operations)

        operations = 0

        assertEquals(0L, counting.multiplication.repeat(times = 1_000_000).over(0L))
        assertEquals(0, operations)
        assertEquals(8L, counting.multiplication.repeat(times = 2).over(2L))
    }

    private val integers = Ring.of(
        addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
        multiplication = Monoid.of(operation = Long::times, neutral = 1L),
    )
}
