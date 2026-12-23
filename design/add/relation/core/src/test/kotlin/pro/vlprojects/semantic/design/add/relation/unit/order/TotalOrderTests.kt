package pro.vlprojects.semantic.design.add.relation.unit.order

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.relation.order.PartialComparison
import pro.vlprojects.semantic.design.add.relation.order.TotalOrder

class TotalOrderTests {

    @Test
    fun `a total order sorts as a comparator`() {
        assertEquals(listOf(1, 2, 3), listOf(3, 1, 2).sortedWith(natural))
    }

    @Test
    fun `a comparison answers every question of the order`() {
        assertTrue(natural(1, 2))
        assertTrue(natural.isLess(1, 2))
        assertTrue(natural.isGreater(2, 1))
        assertTrue(natural.isEquivalent(2, 2))
        assertTrue(natural.isComparable(1, 2))
    }

    @Test
    fun `a partial comparison follows the sign of the comparison`() {
        assertEquals(PartialComparison.LESS, natural.partialCompare(1, 2))
        assertEquals(PartialComparison.EQUAL, natural.partialCompare(2, 2))
        assertEquals(PartialComparison.GREATER, natural.partialCompare(3, 2))
    }

    @Test
    fun `a question of the order takes one comparison`() {
        var comparisons = 0
        val counted = TotalOrder<Int> { left, right ->
            comparisons++
            left.compareTo(right)
        }

        counted.isLess(1, 2)
        counted.partialCompare(1, 2)

        assertEquals(2, comparisons)
    }

    @Test
    fun `the maximum and the minimum take the left of equal elements`() {
        val first = Version(1, "first")
        val second = Version(1, "second")

        assertSame(first, byNumber.max(first, second))
        assertSame(first, byNumber.min(first, second))
        assertEquals(Version(2, "later"), byNumber.max(first, Version(2, "later")))
    }

    @Test
    fun `a value between the bounds includes both bounds`() {
        assertTrue(natural.isBetween(1, low = 1, high = 3))
        assertTrue(natural.isBetween(3, low = 1, high = 3))
        assertFalse(natural.isBetween(4, low = 1, high = 3))
        assertFalse(natural.isBetween(2, low = 3, high = 1))
    }

    @Test
    fun `a total order is taken as it is`() {
        assertSame(natural, TotalOrder.of(natural))
    }

    private data class Version(val number: Int, val label: String)

    private val natural = TotalOrder.of(naturalOrder<Int>())

    private val byNumber = TotalOrder<Version> { left, right -> left.number.compareTo(right.number) }
}
