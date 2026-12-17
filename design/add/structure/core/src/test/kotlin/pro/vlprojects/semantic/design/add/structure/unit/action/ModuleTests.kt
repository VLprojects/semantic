package pro.vlprojects.semantic.design.add.structure.unit.action

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.action.Module
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.Ring

class ModuleTests {

    @Test
    fun `a scalar distributes over a sum of vectors`() {
        assertEquals(
            plane.scaling.over(3L, plane.addition.over(a, b)),
            plane.addition.over(plane.scaling.over(3L, a), plane.scaling.over(3L, b)),
        )
    }

    @Test
    fun `a sum of scalars distributes over a vector`() {
        assertEquals(
            plane.scaling.over(integers.addition.over(2L, 3L), a),
            plane.addition.over(plane.scaling.over(2L, a), plane.scaling.over(3L, a)),
        )
    }

    @Test
    fun `a product of scalars acts one after another`() {
        assertEquals(
            plane.scaling.over(integers.multiplication.over(2L, 3L), a),
            plane.scaling.over(2L, plane.scaling.over(3L, a)),
        )
    }

    @Test
    fun `minus one negates a vector`() {
        assertEquals(plane.addition.inverse.over(a), plane.scaling.over(-1L, a))
    }

    @Test
    fun `the scalars zero and one take no operation`() {
        var operations = 0
        val counting = Module.of(
            scalars = integers,
            addition = vectors,
            scaling = Action { scalar: Long, vector: List<Long> ->
                operations++
                vector.map { coordinate -> scalar * coordinate }
            },
        )

        assertEquals(listOf(0L, 0L), counting.scaling.over(0L, a))
        assertEquals(a, counting.scaling.over(1L, a))
        assertEquals(0, operations)
        assertEquals(listOf(2L, 4L), counting.scaling.over(2L, a))
        assertEquals(1, operations)
    }

    private val a = listOf(1L, 2L)

    private val b = listOf(3L, -5L)

    private val integers = Ring.of(
        addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
        multiplication = Monoid.of(operation = Long::times, neutral = 1L),
    )

    private val vectors = AbelianGroup.of<List<Long>>(
        operation = { left, right -> left.zip(right, Long::plus) },
        neutral = listOf(0L, 0L),
        inverse = UnaryOperation { vector -> vector.map(Long::unaryMinus) },
    )

    private val plane = Module.of(
        scalars = integers,
        addition = vectors,
        scaling = Action { scalar: Long, vector: List<Long> ->
            vector.map { coordinate ->
                scalar *
                    coordinate
            }
        },
    )
}
