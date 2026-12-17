package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.Semilattice

class SemilatticeTests {

    @Test
    fun `a semilattice gives the same value in any order and with any repeats`() {
        assertEquals(setOf("read", "write", "deploy"), roles.over(team, project, team))
        assertEquals(roles.over(team, project), roles.over(project, team, project, team))
    }

    @Test
    fun `a semilattice folds a multiset without its counts`() {
        var operations = 0
        val latest = Semilattice<Int> { left, right ->
            operations++
            maxOf(left, right)
        }

        assertEquals(7, latest.over(Multiset.of(3 to 1_000_000, 7 to 1_000_000)))
        assertEquals(1, operations)
    }

    @Test
    fun `a semilattice rejects an empty multiset`() {
        assertThrows<IllegalArgumentException> { roles.over(Multiset.of<Set<String>>()) }
    }

    @Test
    fun `a semilattice repeats its operation without an operation`() {
        assertEquals(team, roles.repeat(times = 1_000_000).over(team))
    }

    private val team = setOf("read", "write")

    private val project = setOf("read", "deploy")

    private val roles = Semilattice<Set<String>> { left, right -> left + right }
}
