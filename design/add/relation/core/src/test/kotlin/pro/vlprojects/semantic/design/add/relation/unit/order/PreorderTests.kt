package pro.vlprojects.semantic.design.add.relation.unit.order

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.relation.order.Preorder

class PreorderTests {

    @Test
    fun `elements of one level are equivalent but neither is less`() {
        assertTrue(byPriority.isEquivalent(first, second))
        assertFalse(byPriority.isLess(first, second))
        assertFalse(byPriority.isGreater(first, second))
    }

    @Test
    fun `an element below another is less and not greater`() {
        assertTrue(byPriority.isLess(minor, first))
        assertTrue(byPriority.isLessOrEqual(minor, first))
        assertTrue(byPriority.isGreater(first, minor))
        assertTrue(byPriority.isGreaterOrEqual(first, minor))
        assertFalse(byPriority.isEquivalent(minor, first))
    }

    @Test
    fun `elements related neither way are incomparable`() {
        assertFalse(byReachability.isComparable("a", "b"))
        assertTrue(byReachability.isComparable("a", "c"))
    }

    @Test
    fun `comparability tests the reverse only when the direct test fails`() {
        var tests = 0
        val counted = Preorder<Int> { left, right ->
            tests++
            left <= right
        }

        counted.isComparable(1, 2)

        assertEquals(1, tests)
    }

    private data class Task(val name: String, val priority: Int)

    private val minor = Task("minor", 1)

    private val first = Task("first", 2)

    private val second = Task("second", 2)

    private val byPriority = Preorder<Task> { left, right -> left.priority <= right.priority }

    private val edges = mapOf("a" to setOf("c"), "b" to setOf("c"), "c" to emptySet())

    private val byReachability = Preorder<String> { left, right ->
        when (left) {
            right -> true
            else -> right in edges.getValue(left)
        }
    }
}
