package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid

class CommutativeMonoidTests {

    @Test
    fun `a commutative monoid built by the factory holds its operation and neutral element`() {
        assertEquals(8L, total.over(5L, 3L))
        assertEquals(0L, total.neutral)
    }

    @Test
    fun `a commutative monoid folds a multiset by counts`() {
        assertEquals(50_000_597L, total.over(Multiset.of(199L to 3, 50L to 1_000_000)))
    }

    @Test
    fun `a commutative monoid over no operands gives the neutral element`() {
        assertEquals(0L, total.over(emptyList()))
        assertEquals(0L, total.over(Multiset.of<Long>()))
    }

    @Test
    fun `a commutative monoid does not depend on the order of operands`() {
        assertEquals(total.over(1L, 2L, 3L), total.over(3L, 1L, 2L))
    }

    private val total = CommutativeMonoid.of(operation = Long::plus, neutral = 0L)
}
