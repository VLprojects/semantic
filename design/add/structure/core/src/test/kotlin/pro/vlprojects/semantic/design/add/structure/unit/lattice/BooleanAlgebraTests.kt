package pro.vlprojects.semantic.design.add.structure.unit.lattice

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.lattice.BooleanAlgebra
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

class BooleanAlgebraTests {

    @Test
    fun `an element and its complement join to the top and meet at the bottom`() {
        assertEquals(-1L, flags.join.over(READ, flags.complement.over(READ)))
        assertEquals(0L, flags.meet.over(READ, flags.complement.over(READ)))
    }

    @Test
    fun `the complement of the complement is the element`() {
        assertEquals(READ, flags.complement.over(flags.complement.over(READ)))
    }

    @Test
    fun `the complement swaps the bounds`() {
        assertEquals(-1L, flags.complement.over(0L))
        assertEquals(0L, flags.complement.over(-1L))
    }

    @Test
    fun `the complement of a join is the meet of the complements`() {
        assertEquals(
            flags.complement.over(flags.join.over(READ, WRITE)),
            flags.meet.over(flags.complement.over(READ), flags.complement.over(WRITE)),
        )
    }

    @Test
    fun `the complement of a meet is the join of the complements`() {
        assertEquals(
            flags.complement.over(flags.meet.over(READ, WRITE)),
            flags.join.over(flags.complement.over(READ), flags.complement.over(WRITE)),
        )
    }

    @Test
    fun `granted and not revoked leaves what was not revoked`() {
        val granted = flags.join.over(READ, WRITE, DEPLOY)

        assertEquals(flags.join.over(READ, WRITE), flags.meet.over(granted, flags.complement.over(DEPLOY)))
    }

    @Test
    fun `a multiset that holds a bound folds with no operation`() {
        var operations = 0
        val counting = BooleanAlgebra.of(
            join = BoundedSemilattice.of(
                operation = { left: Long, right: Long ->
                    operations++
                    left or right
                },
                neutral = 0L,
            ),
            meet = BoundedSemilattice.of(
                operation = { left: Long, right: Long ->
                    operations++
                    left and right
                },
                neutral = -1L,
            ),
            complement = UnaryOperation(Long::inv),
        )

        assertEquals(-1L, counting.join.over(Multiset.of(READ to 3, -1L to 1, WRITE to 2)))
        assertEquals(0L, counting.meet.over(Multiset.of(READ to 3, 0L to 1, WRITE to 2)))
        assertEquals(0, operations)
    }

    private val flags = BooleanAlgebra.of(
        join = BoundedSemilattice.of(operation = Long::or, neutral = 0L),
        meet = BoundedSemilattice.of(operation = Long::and, neutral = -1L),
        complement = UnaryOperation(Long::inv),
    )

    private companion object {
        const val READ = 1L
        const val WRITE = 2L
        const val DEPLOY = 4L
    }
}
