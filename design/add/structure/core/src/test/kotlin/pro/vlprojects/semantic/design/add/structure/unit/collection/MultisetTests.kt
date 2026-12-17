package pro.vlprojects.semantic.design.add.structure.unit.collection

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.collection.Multiset

class MultisetTests {

    @Test
    fun `a multiset counts its elements`() {
        val cart = Multiset.of("apple" to 3, "pear" to 2)

        assertEquals(3, cart.count("apple"))
        assertEquals(0, cart.count("plum"))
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
