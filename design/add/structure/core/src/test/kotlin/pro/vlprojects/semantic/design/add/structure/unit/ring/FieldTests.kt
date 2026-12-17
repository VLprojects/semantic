package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.Field
import java.math.BigInteger

class FieldTests {

    @Test
    fun `an element times its reciprocal is one`() {
        (1L..6L).forEach { operand ->
            assertEquals(1L, residues.multiplication.over(operand, residues.reciprocal.over(operand)))
        }
    }

    @Test
    fun `division by the reciprocal solves an equation of multiplication`() {
        val solution = residues.multiplication.over(residues.reciprocal.over(3L), 5L)

        assertEquals(5L, residues.multiplication.over(3L, solution))
    }

    @Test
    fun `a product of nonzero elements is not zero`() {
        (1L..6L).forEach { left ->
            (1L..6L).forEach { right ->
                assertNotEquals(0L, residues.multiplication.over(left, right))
            }
        }
    }

    @Test
    fun `a field is a commutative ring`() {
        assertEquals(residues.multiplication.over(3L, 5L), residues.multiplication.over(5L, 3L))
        assertEquals(4L, residues.addition.inverse.over(3L))
    }

    private val residues = Field.of<Long>(
        addition = AbelianGroup.of(
            operation = { left, right -> (left + right).mod(MODULUS) },
            neutral = 0L,
            inverse = UnaryOperation { operand -> (-operand).mod(MODULUS) },
        ),
        multiplication = CommutativeMonoid.of(operation = { left, right -> (left * right).mod(MODULUS) }, neutral = 1L),
        reciprocal = UnaryOperation { operand ->
            operand
                .let(BigInteger::valueOf)
                .modInverse(BigInteger.valueOf(MODULUS))
                .toLong()
        },
    )

    private companion object {
        const val MODULUS = 7L
    }
}
