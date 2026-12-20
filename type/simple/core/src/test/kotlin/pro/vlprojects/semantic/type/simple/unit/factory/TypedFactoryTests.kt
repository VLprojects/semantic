package pro.vlprojects.semantic.type.simple.unit.factory

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.simple.unit.Email
import pro.vlprojects.semantic.type.simple.unit.Quantity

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
        assertEquals(Quantity.of(42), Quantity.parse("42"))
    }

    @Test
    fun `a factory keeps the invariant of a parsed typed value`() {
        assertThrows<IllegalArgumentException> { Email.parse("not an email") }
    }

    @Test
    fun `a factory fails to parse text that is not a value`() {
        assertThrows<NumberFormatException> { Quantity.parse("many") }
    }
}
