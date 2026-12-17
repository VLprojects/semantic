package pro.vlprojects.semantic.design.add.structure.unit.collection

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.collection.toMultiset

class MultisetExtensionsTests {

    @Test
    fun `a collection is counted into a multiset`() {
        assertEquals(Multiset.of("a" to 2, "b" to 1), listOf("a", "b", "a").toMultiset())
    }
}
