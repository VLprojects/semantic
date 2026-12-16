package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.splitWith

class CollectionExtensionsTests {

    private val isPositive = Predicate<Int> { number -> number > 0 }

    private val numbers = listOf(3, -1, 2, -4)

    @Test
    fun `a predicate is invoked as a function`() {
        assertTrue(isPositive(1))
        assertFalse(isPositive(-1))
    }

    @Test
    fun `all holds when every target matches`() {
        assertTrue(listOf(1, 2).all(isPositive))
        assertFalse(numbers.all(isPositive))
    }

    @Test
    fun `any holds when some target matches`() {
        assertTrue(numbers.any(isPositive))
        assertFalse(listOf(-1, -2).any(isPositive))
    }

    @Test
    fun `none holds when no target matches`() {
        assertTrue(listOf(-1, -2).none(isPositive))
        assertFalse(numbers.none(isPositive))
    }

    @Test
    fun `count gives the number of matching targets`() {
        assertEquals(2, numbers.count(isPositive))
    }

    @Test
    fun `filter keeps the matching targets and filter not keeps the others`() {
        assertEquals(listOf(3, 2), numbers.filter(isPositive))
        assertEquals(listOf(-1, -4), numbers.filterNot(isPositive))
    }

    @Test
    fun `first or null gives the first matching target`() {
        assertEquals(3, numbers.firstOrNull(isPositive))
        assertNull(listOf(-1).firstOrNull(isPositive))
    }

    @Test
    fun `all stops at the first mismatch and any stops at the first match`() {
        val evaluated = mutableListOf<Int>()
        val isTrackedPositive = Predicate<Int> { number -> evaluated.add(number) && number > 0 }

        numbers.all(isTrackedPositive)
        numbers.any(isTrackedPositive)

        assertEquals(listOf(3, -1, 3), evaluated)
    }

    @Test
    fun `a sequence is filtered lazily`() {
        val evaluated = mutableListOf<Int>()
        val isTrackedPositive = Predicate<Int> { number -> evaluated.add(number) && number > 0 }

        val positives = numbers
            .asSequence()
            .filter(isTrackedPositive)

        assertTrue(evaluated.isEmpty())
        assertEquals(3, positives.first())
        assertEquals(listOf(3), evaluated)
    }

    @Test
    fun `split with gives the matching and the other targets`() {
        assertEquals(listOf(3, 2) to listOf(-1, -4), numbers.splitWith(isPositive))
        assertEquals(listOf(3, 2) to listOf(-1, -4), numbers.asSequence().splitWith(isPositive))
    }
}
