package pro.vlprojects.semantic.design.add.structure.unit.lattice

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.lattice.BoundedLattice

class BoundedLatticeTests {

    @Test
    fun `the bottom is neutral in the join and the top in the meet`() {
        assertEquals(editor, rights.join.over(emptySet(), editor))
        assertEquals(editor, rights.meet.over(everything, editor))
    }

    @Test
    fun `no operands give the bottom in the join and the top in the meet`() {
        assertEquals(emptySet<String>(), rights.join.over(emptyList()))
        assertEquals(everything, rights.meet.over(emptyList()))
    }

    @Test
    fun `the top absorbs in the join and the bottom in the meet`() {
        assertEquals(everything, rights.join.over(editor, everything))
        assertEquals(emptySet<String>(), rights.meet.over(editor, emptySet()))
    }

    @Test
    fun `the join stops at the first top and the meet at the first bottom`() {
        var operations = 0
        val counting = BoundedLattice.of(
            join = BoundedSemilattice.of(
                operation = { left: Int, right: Int ->
                    operations++
                    maxOf(left, right)
                },
                neutral = 0,
            ),
            meet = BoundedSemilattice.of(
                operation = { left: Int, right: Int ->
                    operations++
                    minOf(left, right)
                },
                neutral = 10,
            ),
        )

        assertEquals(10, counting.join.over(listOf(3, 10, 5, 7)))
        assertEquals(1, operations)

        operations = 0

        assertEquals(0, counting.meet.over(listOf(3, 0, 5, 7)))
        assertEquals(1, operations)

        operations = 0

        assertEquals(10, counting.join.over(Multiset.of(3 to 2, 10 to 1, 5 to 4)))
        assertEquals(0, counting.meet.over(Multiset.of(3 to 2, 0 to 1, 5 to 4)))
        assertEquals(0, operations)
    }

    private val everything = setOf("read", "write", "approve", "deploy")

    private val editor = setOf("read", "write")

    private val rights = BoundedLattice.of<Set<String>>(
        join = BoundedSemilattice.of(operation = { left, right -> left + right }, neutral = emptySet()),
        meet = BoundedSemilattice.of(operation = { left, right -> left intersect right }, neutral = everything),
    )
}
