package pro.vlprojects.semantic.design.add.structure.unit.lattice

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.lattice.Lattice

class LatticeTests {

    @Test
    fun `a lattice built by the factory holds its join and meet`() {
        assertEquals(setOf("read", "write", "approve"), rights.join.over(editor, reviewer))
        assertEquals(setOf("read"), rights.meet.over(editor, reviewer))
    }

    @Test
    fun `the join absorbs the meet`() {
        assertEquals(editor, rights.join.over(editor, rights.meet.over(editor, reviewer)))
    }

    @Test
    fun `the meet absorbs the join`() {
        assertEquals(editor, rights.meet.over(editor, rights.join.over(editor, reviewer)))
    }

    @Test
    fun `the join and the meet define one order`() {
        val viewer = setOf("read")

        assertEquals(editor, rights.join.over(viewer, editor))
        assertEquals(viewer, rights.meet.over(viewer, editor))
    }

    private val editor = setOf("read", "write")

    private val reviewer = setOf("read", "approve")

    private val rights = Lattice.of<Set<String>>(
        join = { left, right -> left + right },
        meet = { left, right -> left intersect right },
    )
}
