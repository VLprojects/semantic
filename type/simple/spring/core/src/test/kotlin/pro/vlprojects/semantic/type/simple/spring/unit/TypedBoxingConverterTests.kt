package pro.vlprojects.semantic.type.simple.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import java.util.UUID

class TypedBoxingConverterTests {

    private val conversionService = DefaultConversionService()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })
    }

    @Test
    fun `converts a value to a typed value through its factory`() {
        val typed = conversionService.convert(uuid, CartId::class.java)

        assertEquals(CartId.of(uuid), typed)
    }

    @Test
    fun `converts text to a typed value through a registered converter`() {
        val typed = conversionService.convert(uuid.toString(), CartId::class.java)

        assertEquals(CartId.of(uuid), typed)
    }

    @Test
    fun `converts a value of another type to a typed value through a registered converter`() {
        val typed = conversionService.convert(3L, Quantity::class.java)

        assertEquals(Quantity.of(3), typed)
    }

    @Test
    fun `keeps the invariant of a converted typed value`() {
        assertThrows<ConversionFailedException> { conversionService.convert("not an email", Email::class.java) }
    }

    @Test
    fun `converts no value to no typed value`() {
        val typed = conversionService.convert(null, CartId::class.java)

        assertNull(typed)
    }

    @Test
    fun `does not convert to a typed value without a declared factory`() {
        assertFalse(conversionService.canConvert(String::class.java, Title::class.java))
    }

    @Test
    fun `does not convert a typed value to another typed value`() {
        assertFalse(conversionService.canConvert(CartId::class.java, OrderId::class.java))
    }

    @Test
    fun `converts a value to a typed value through a factory of its own class`() {
        val typed = conversionService.convert("12", Barcode::class.java)

        assertEquals(BarcodeFactory().of(12), typed)
    }

    @Test
    fun `fails to convert text that is not a value`() {
        assertThrows<ConversionFailedException> { conversionService.convert("not a uuid", CartId::class.java) }
    }

    @Test
    fun `converts blank text to no typed value as the registered converter does`() {
        val typed = conversionService.convert("", CartId::class.java)

        assertNull(typed)
    }

    @Test
    fun `does not convert a source the value cannot be converted from`() {
        assertFalse(conversionService.canConvert(Boolean::class.javaObjectType, CartId::class.java))
    }

    @Test
    fun `fails to convert to a typed value through a declared factory of another type`() {
        assertThrows<ConversionFailedException> { conversionService.convert("user@example.com", Login::class.java) }
    }
}
