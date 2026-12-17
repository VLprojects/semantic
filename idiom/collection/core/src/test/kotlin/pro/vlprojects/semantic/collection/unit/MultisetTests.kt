package pro.vlprojects.semantic.collection.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.collection.Multiset

class MultisetTests {

    private val cart = Multiset.of("apple" to 3, "pear" to 2)

    @Test
    fun `a multiset counts its elements`() {
        assertEquals(3, cart.count("apple"))
        assertEquals(0, cart.count("plum"))
    }

    @Test
    fun `the size of a multiset counts all occurrences`() {
        assertEquals(5, cart.size)
    }

    @Test
    fun `the size of a multiset saturates at the largest integer`() {
        assertEquals(Int.MAX_VALUE, Multiset.of("apple" to Int.MAX_VALUE, "pear" to 1).size)
    }

    @Test
    fun `a multiset gives each element once`() {
        assertEquals(setOf("apple", "pear"), cart.elements)
    }

    @Test
    fun `a multiset gives each element with its count`() {
        assertEquals(setOf(Multiset.Entry("apple", 3), Multiset.Entry("pear", 2)), cart.entries)
    }

    @Test
    fun `an entry is destructured into its element and count`() {
        val (element, count) = Multiset.Entry("apple", 3)

        assertEquals("apple", element)
        assertEquals(3, count)
    }

    @Test
    fun `a multiset iterates each element as many times as it occurs`() {
        assertEquals(listOf("apple", "apple", "apple", "pear", "pear"), cart.toList())
    }

    @Test
    fun `a multiset contains only the elements that occur`() {
        assertTrue("apple" in cart)
        assertFalse("plum" in cart)
    }

    @Test
    fun `a multiset does not change with the map it is built from`() {
        val counts = mutableMapOf("apple" to 3)
        val basket = Multiset.of(counts)

        counts["apple"] = 5

        assertEquals(3, basket.count("apple"))
    }

    @Test
    fun `a multiset does not change with the elements it gives out`() {
        (cart.elements as MutableSet<String>).remove("apple")

        assertEquals(3, cart.count("apple"))
    }

    @Test
    fun `counts of one element listed twice are added`() {
        assertEquals(Multiset.of("apple" to 3), Multiset.of("apple" to 1, "apple" to 2))
    }

    @Test
    fun `a multiset is built from a map of counts`() {
        assertEquals(Multiset.of("apple" to 3), Multiset.of(mapOf("apple" to 3)))
    }

    @Test
    fun `a count below one is rejected`() {
        assertThrows<IllegalArgumentException> { Multiset.of("apple" to 0) }
        assertThrows<IllegalArgumentException> { Multiset.of(mapOf("apple" to -1)) }
    }
}
