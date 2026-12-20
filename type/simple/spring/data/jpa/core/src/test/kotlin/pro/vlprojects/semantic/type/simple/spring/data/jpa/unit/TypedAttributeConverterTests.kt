package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class TypedAttributeConverterTests {

    private val converter = PhoneConverter()

    @Test
    fun `a typed value is converted to its value`() {
        assertEquals("+70000000000", converter.convertToDatabaseColumn(Phone.of("+70000000000")))
    }

    @Test
    fun `a value is converted to a typed value by its factory`() {
        assertEquals(Phone.of("+70000000000"), converter.convertToEntityAttribute("+70000000000"))
    }

    @Test
    fun `null is converted to null`() {
        assertNull(converter.convertToDatabaseColumn(null))
        assertNull(converter.convertToEntityAttribute(null))
    }
}
