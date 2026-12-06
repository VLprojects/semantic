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
}
