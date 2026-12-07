package pro.vlprojects.semantic.type.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.spring.ValueToTypedConverter
import java.util.UUID

class ValueToTypedConverterTests {

    private val conversionService = DefaultConversionService()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    init {
        conversionService.addConverter(ValueToTypedConverter { conversionService })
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
}
