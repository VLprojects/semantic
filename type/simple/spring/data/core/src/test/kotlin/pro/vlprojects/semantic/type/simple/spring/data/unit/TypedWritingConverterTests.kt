package pro.vlprojects.semantic.type.simple.spring.data.unit

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.simple.spring.data.TypedWritingConverter
import java.util.UUID

class TypedWritingConverterTests {

    private val converter = TypedWritingConverter()

    private val cartIdType = TypeDescriptor.valueOf(CartId::class.java)

    @Test
    fun `writes a typed value where the store takes any value`() {
        assertTrue(converter.matches(cartIdType, TypeDescriptor.valueOf(Any::class.java)))
    }

    @Test
    fun `writes a typed value where the store takes its value`() {
        assertTrue(converter.matches(cartIdType, TypeDescriptor.valueOf(UUID::class.java)))
    }

    @Test
    fun `writes a typed value where the store takes its primitive value`() {
        val quantityType = TypeDescriptor.valueOf(Quantity::class.java)

        assertTrue(converter.matches(quantityType, TypeDescriptor.valueOf(Long::class.javaPrimitiveType)))
    }

    @Test
    fun `leaves a target of another type to the converters of the store`() {
        assertFalse(converter.matches(cartIdType, TypeDescriptor.valueOf(String::class.java)))
    }
}
