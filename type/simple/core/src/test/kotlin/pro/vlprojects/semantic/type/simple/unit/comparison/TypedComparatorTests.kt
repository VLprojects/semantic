package pro.vlprojects.semantic.type.simple.unit.comparison

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.comparison.TypedComparator
import pro.vlprojects.semantic.type.simple.unit.Email

class TypedComparatorTests {

    private val emails = listOf("c@x.y", "a@x.y", "B@x.y").map(Email::of)

    @Test
    fun `a comparator orders typed values in the natural order of their values`() {
        assertEquals(
            listOf("B@x.y", "a@x.y", "c@x.y").map(Email::of),
            this.emails.sortedWith(TypedComparator.naturalOrder()),
        )
    }

    @Test
    fun `a comparator orders typed values in the reverse order of their values`() {
        assertEquals(
            listOf("c@x.y", "a@x.y", "B@x.y").map(Email::of),
            this.emails.sortedWith(TypedComparator.reverseOrder()),
        )
    }

    @Test
    fun `a comparator orders typed values in a given order of their values`() {
        assertEquals(
            listOf("a@x.y", "B@x.y", "c@x.y").map(Email::of),
            this.emails.sortedWith(TypedComparator.of(String.CASE_INSENSITIVE_ORDER)),
        )
    }
}
