package pro.vlprojects.semantic.helper.unit.collection

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.helper.collection.isEqualCollectionTo
import pro.vlprojects.semantic.helper.collection.toCardinalityMap
import pro.vlprojects.semantic.helper.collection.unorderedHashCode

class CollectionHelperTests {

    @Test
    fun `the same elements in another order are the same`() {
        assertTrue(listOf(1, 2, 2).isEqualCollectionTo(listOf(2, 1, 2)))
    }

    @Test
    fun `a list and a set of the same elements are the same`() {
        assertTrue(listOf(1, 2).isEqualCollectionTo(setOf(2, 1)))
    }

    @Test
    fun `a repeated element is counted`() {
        assertFalse(listOf(1, 1, 2).isEqualCollectionTo(listOf(1, 2, 2)))
    }

    @Test
    fun `a missing element makes them differ`() {
        assertFalse(listOf(1, 2).isEqualCollectionTo(listOf(1, 3)))
        assertFalse(listOf(1, 2).isEqualCollectionTo(listOf(1, 2, 3)))
    }

    @Test
    fun `empty collections are the same`() {
        assertTrue(emptyList<Int>().isEqualCollectionTo(emptySet()))
    }

    @Test
    fun `a null element is an element`() {
        assertTrue(listOf("a", null).isEqualCollectionTo(listOf(null, "a")))
        assertFalse(listOf("a", null).isEqualCollectionTo(listOf("a", "b")))
    }

    @Test
    fun `the hash code does not depend on the order`() {
        assertEquals(listOf("a", "b", null).unorderedHashCode(), listOf(null, "b", "a").unorderedHashCode())
    }

    @Test
    fun `the hash code of an empty collection is zero`() {
        assertEquals(0, emptyList<String>().unorderedHashCode())
    }

    @Test
    fun `every element is counted as many times as it occurs`() {
        assertEquals(mapOf("a" to 2, "b" to 1, null to 1), listOf("a", "b", "a", null).toCardinalityMap())
    }

    @Test
    fun `an empty collection has an empty map`() {
        assertEquals(emptyMap<String, Int>(), emptyList<String>().toCardinalityMap())
    }
}
