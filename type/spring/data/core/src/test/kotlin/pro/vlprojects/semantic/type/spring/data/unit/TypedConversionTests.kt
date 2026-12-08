package pro.vlprojects.semantic.type.spring.data.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.convert.CustomConversions
import org.springframework.data.convert.CustomConversions.StoreConversions
import pro.vlprojects.semantic.type.spring.data.TypedReadingConverter
import pro.vlprojects.semantic.type.spring.data.TypedWritingConverter
import java.util.UUID

class TypedConversionTests {

    private val conversionService = DefaultConversionService()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    private val uuidType = TypeDescriptor.valueOf(UUID::class.java)

    private val cartIdType = TypeDescriptor.valueOf(CartId::class.java)

    init {
        CustomConversions(
            StoreConversions.NONE,
            listOf(TypedReadingConverter { conversionService }, TypedWritingConverter()),
        ).registerConvertersIn(conversionService)
    }

    @Test
    fun `reads a typed value through its factory`() {
        val typed = conversionService.convert(uuid, CartId::class.java)

        assertEquals(CartId.of(uuid), typed)
    }

    @Test
    fun `reads a typed value from a value of another type`() {
        val typed = conversionService.convert(3, Quantity::class.java)

        assertEquals(Quantity.of(3L), typed)
    }

    @Test
    fun `writes a typed value as its value`() {
        val value = conversionService.convert(CartId.of(uuid), UUID::class.java)

        assertEquals(uuid, value)
    }

    @Test
    fun `reads no value as no typed value`() {
        val typed = conversionService.convert(
            null,
            TypeDescriptor.valueOf(UUID::class.java),
            TypeDescriptor.valueOf(CartId::class.java),
        )

        assertNull(typed)
    }

    @Test
    fun `writes no typed value as no value`() {
        val value = conversionService.convert(
            null,
            TypeDescriptor.valueOf(CartId::class.java),
            TypeDescriptor.valueOf(UUID::class.java),
        )

        assertNull(value)
    }

    @Test
    fun `fails to read a value the type rejects`() {
        assertThrows<ConversionFailedException> { conversionService.convert("not an email", Email::class.java) }
    }
}
