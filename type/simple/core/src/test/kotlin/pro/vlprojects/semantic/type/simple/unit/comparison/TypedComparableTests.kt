package pro.vlprojects.semantic.type.simple.unit.comparison

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.unit.Quantity

class TypedComparableTests {

    @Test
    fun `typed values compare by their values`() {
        assertTrue(Quantity.of(1) < Quantity.of(2))
        assertEquals(0, Quantity.of(2).compareTo(Quantity.of(2)))
    }

    @Test
    fun `typed values sort in the order of their values`() {
        val quantities = listOf(3, 1, 2).map(Quantity::of)

        assertEquals(listOf(1, 2, 3).map(Quantity::of), quantities.sorted())
        assertEquals(Quantity.of(3), quantities.max())
    }
}
