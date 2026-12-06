package pro.vlprojects.semantic.type.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class TypedFactoryTests {

    @Test
    fun `a factory creates a typed value of the value`() {
        assertEquals(3, Quantity.of(3).value)
    }

    @Test
    fun `a factory keeps the invariant of the typed value`() {
        assertThrows<IllegalArgumentException> { Email.of("not an email") }
    }

    @Test
    fun `a factory parses a typed value from text`() {
        assertEquals(Email.of("a@b.c"), Email.parse(" a@b.c "))
        assertEquals(Quantity.of(42), Quantity.parse("42"))
    }

    @Test
    fun `a factory fails to parse text that is not a value`() {
        assertThrows<NumberFormatException> { Quantity.parse("many") }
    }

    @Test
    fun `a factory formats a typed value as text`() {
        assertEquals("42 pcs", Quantity.format(Quantity.of(42)))
    }

    @Test
    fun `a factory formats a typed value as the value by default`() {
        assertEquals("a@b.c", Email.format(Email.of("a@b.c")))
    }
}
