package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice

class BoundedSemilatticeTests {

    @Test
    fun `a bounded semilattice built by the factory holds its operation and neutral element`() {
        assertEquals(setOf("created", "paid"), seen.over(setOf("created"), setOf("paid")))
        assertEquals(emptySet<String>(), seen.neutral)
    }

    @Test
    fun `a bounded semilattice gives the same value in any order and with any repeats`() {
        assertEquals(seen.over(first, second), seen.over(second, first, second))
    }

    @Test
    fun `a bounded semilattice over no operands gives the neutral element`() {
        assertEquals(emptySet<String>(), seen.over(emptyList()))
        assertEquals(emptySet<String>(), seen.over(Multiset.of<Set<String>>()))
    }

    private val first = setOf("created", "paid")

    private val second = setOf("paid", "shipped")

    private val seen = BoundedSemilattice.of<Set<String>>(operation = { left, right ->
        left + right
    }, neutral = emptySet())
}
