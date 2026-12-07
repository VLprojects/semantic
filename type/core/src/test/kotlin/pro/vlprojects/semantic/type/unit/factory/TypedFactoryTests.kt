package pro.vlprojects.semantic.type.unit.factory

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.unit.Email
import pro.vlprojects.semantic.type.unit.Fragile
import pro.vlprojects.semantic.type.unit.Quantity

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

    @Test
    fun `a factory creates a typed value or null`() {
        assertEquals(Email.of("user@example.com"), Email.createOrNull("user@example.com"))
    }

    @Test
    fun `a factory gives null for a value that breaks the invariant`() {
        assertNull(Email.createOrNull("not an email"))
    }

    @Test
    fun `a factory creates a typed value or the default`() {
        assertEquals(Quantity.of(3), Quantity.createOrDefault(3, Quantity.of(0)))
    }

    @Test
    fun `a factory gives the default for a value that breaks the invariant`() {
        val fallback = Email.of("fallback@example.com")

        assertEquals(fallback, Email.createOrDefault("not an email", fallback))
    }

    @Test
    fun `a factory creates a typed value without computing the default`() {
        assertEquals(Quantity.of(3), Quantity.createOrElse(3) { error("Default is computed") })
    }

    @Test
    fun `a factory computes the default for a value that breaks the invariant`() {
        val fallback = Email.of("fallback@example.com")

        assertEquals(fallback, Email.createOrElse("not an email") { fallback })
    }

    @Test
    fun `a factory parses a typed value or null`() {
        assertEquals(Quantity.of(42), Quantity.parseOrNull("42"))
    }

    @Test
    fun `a factory gives null for parsed text that breaks the invariant`() {
        assertNull(Email.parseOrNull("not an email"))
    }

    @Test
    fun `a factory gives null for text that is not a value`() {
        assertNull(Quantity.parseOrNull("many"))
    }

    @Test
    fun `a factory parses a typed value or the default`() {
        assertEquals(Quantity.of(42), Quantity.parseOrDefault("42", Quantity.of(0)))
    }

    @Test
    fun `a factory gives the default for text that is not a value`() {
        assertEquals(Quantity.of(0), Quantity.parseOrDefault("many", Quantity.of(0)))
    }

    @Test
    fun `a factory parses a typed value without computing the default`() {
        assertEquals(Quantity.of(42), Quantity.parseOrElse("42") { error("Default is computed") })
    }

    @Test
    fun `a factory computes the default for text that is not a value`() {
        assertEquals(Quantity.of(0), Quantity.parseOrElse("many") { Quantity.of(0) })
    }

    @Test
    fun `a factory does not swallow an error of the typed value`() {
        assertThrows<StackOverflowError> { Fragile.createOrNull("text") }
    }

    @Test
    fun `a factory does not swallow an error of a parsed typed value`() {
        assertThrows<StackOverflowError> { Fragile.parseOrNull("text") }
    }
}
