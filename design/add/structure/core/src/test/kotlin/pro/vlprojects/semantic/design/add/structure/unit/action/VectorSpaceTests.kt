package pro.vlprojects.semantic.design.add.structure.unit.action

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.action.VectorSpace
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.Field
import java.math.BigInteger

class VectorSpaceTests {

    @Test
    fun `a scaling by a nonzero scalar is undone by its inverse`() {
        (1L..6L).forEach { scalar ->
            val inverse = residues.multiplication.inverse.over(scalar)

            assertEquals(a, plane.scaling.over(inverse, plane.scaling.over(scalar, a)))
        }
    }

    @Test
    fun `a nonzero scalar scales a nonzero vector to a nonzero vector`() {
        (1L..6L).forEach { scalar ->
            assertNotEquals(plane.addition.neutral, plane.scaling.over(scalar, a))
        }
    }

    @Test
    fun `the scalars zero and one take no operation`() {
        var operations = 0
        val counting = VectorSpace.of(
            scalars = residues,
            addition = vectors,
            scaling = Action { scalar: Long, vector: List<Long> ->
                operations++
                vector.map { coordinate -> (scalar * coordinate).mod(MODULUS) }
            },
        )

        assertEquals(listOf(0L, 0L), counting.scaling.over(0L, a))
        assertEquals(a, counting.scaling.over(1L, a))
        assertEquals(0, operations)
    }

    private val a = listOf(1L, 3L)

    private val residues = Field.of<Long>(
        addition = AbelianGroup.of(
            operation = { left, right -> (left + right).mod(MODULUS) },
            neutral = 0L,
            inverse = UnaryOperation { operand -> (-operand).mod(MODULUS) },
        ),
        multiplication = AbelianGroup.of(
            operation = { left, right -> (left * right).mod(MODULUS) },
            neutral = 1L,
            inverse = UnaryOperation { operand ->
                operand
                    .let(BigInteger::valueOf)
                    .modInverse(BigInteger.valueOf(MODULUS))
                    .toLong()
            },
        ),
    )

    private val vectors = AbelianGroup.of<List<Long>>(
        operation = { left, right -> left.zip(right) { first, second -> (first + second).mod(MODULUS) } },
        neutral = listOf(0L, 0L),
        inverse = UnaryOperation { vector -> vector.map { coordinate -> (-coordinate).mod(MODULUS) } },
    )

    private val plane = VectorSpace.of(
        scalars = residues,
        addition = vectors,
        scaling = Action { scalar: Long, vector: List<Long> ->
            vector.map { coordinate -> (scalar * coordinate).mod(MODULUS) }
        },
    )

    private companion object {
        const val MODULUS = 7L
    }
}
