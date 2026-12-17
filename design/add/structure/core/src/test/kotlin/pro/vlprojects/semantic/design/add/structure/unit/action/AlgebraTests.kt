package pro.vlprojects.semantic.design.add.structure.unit.action

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.action.Algebra
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.CommutativeRing

class AlgebraTests {

    @Test
    fun `a scalar passes through a product`() {
        val product = matrices.multiplication.over(rotation, shear)

        assertEquals(
            matrices.scaling.over(2L, product),
            matrices.multiplication.over(matrices.scaling.over(2L, rotation), shear),
        )
        assertEquals(
            matrices.scaling.over(2L, product),
            matrices.multiplication.over(rotation, matrices.scaling.over(2L, shear)),
        )
    }

    @Test
    fun `scalars are gathered out of a product`() {
        assertEquals(
            matrices.scaling.over(6L, matrices.multiplication.over(rotation, shear)),
            matrices.multiplication.over(matrices.scaling.over(2L, rotation), matrices.scaling.over(3L, shear)),
        )
    }

    @Test
    fun `the product of matrices does not commute`() {
        assertNotEquals(matrices.multiplication.over(rotation, shear), matrices.multiplication.over(shear, rotation))
    }

    @Test
    fun `a product stops at the zero matrix`() {
        var operations = 0
        val counting = Algebra.of(
            scalars = integers,
            addition = sums,
            multiplication = Monoid.of(
                operation = { left: List<Long>, right: List<Long> ->
                    operations++
                    multiply(left, right)
                },
                neutral = IDENTITY,
            ),
            scaling = scaling,
        )

        assertEquals(ZERO, counting.multiplication.over(listOf(rotation, ZERO, shear, rotation)))
        assertEquals(1, operations)
    }

    private val rotation = listOf(0L, -1L, 1L, 0L)

    private val shear = listOf(1L, 1L, 0L, 1L)

    private val integers = CommutativeRing.of(
        addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
        multiplication = CommutativeMonoid.of(operation = Long::times, neutral = 1L),
    )

    private val sums = AbelianGroup.of<List<Long>>(
        operation = { left, right -> left.zip(right, Long::plus) },
        neutral = ZERO,
        inverse = UnaryOperation { matrix -> matrix.map(Long::unaryMinus) },
    )

    private val scaling = Action { scalar: Long, matrix: List<Long> -> matrix.map { entry -> scalar * entry } }

    private val matrices = Algebra.of(
        scalars = integers,
        addition = sums,
        multiplication = Monoid.of(operation = ::multiply, neutral = IDENTITY),
        scaling = scaling,
    )

    private fun multiply(left: List<Long>, right: List<Long>) = listOf(
        left[0] * right[0] + left[1] * right[2],
        left[0] * right[1] + left[1] * right[3],
        left[2] * right[0] + left[3] * right[2],
        left[2] * right[1] + left[3] * right[3],
    )

    private companion object {
        val ZERO = listOf(0L, 0L, 0L, 0L)
        val IDENTITY = listOf(1L, 0L, 0L, 1L)
    }
}
