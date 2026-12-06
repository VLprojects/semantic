package pro.vlprojects.semantic.type.unit.comparison

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.comparison.compareByValue
import pro.vlprojects.semantic.type.unit.Email

class TypedComparatorsTests {

    private val emails = listOf("c@x.y", "a@x.y", "B@x.y").map(Email::of)

    @Test
    fun `a comparator orders typed values by their values`() {
        assertEquals(
            listOf("B@x.y", "a@x.y", "c@x.y").map(Email::of),
            this.emails.sortedWith(compareByValue()),
        )
    }

    @Test
    fun `a comparator orders typed values by a given order of their values`() {
        assertEquals(
            listOf("a@x.y", "B@x.y", "c@x.y").map(Email::of),
            this.emails.sortedWith(compareByValue(String.CASE_INSENSITIVE_ORDER)),
        )
    }
}
