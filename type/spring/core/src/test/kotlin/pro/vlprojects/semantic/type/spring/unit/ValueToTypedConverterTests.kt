package pro.vlprojects.semantic.type.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.spring.addTypedConverters
import java.util.UUID

class ValueToTypedConverterTests {

    private val conversionService = DefaultConversionService().apply { addTypedConverters() }

    private val identifier = UUID.randomUUID()

    @Test
    fun `a value converts to a typed value through its factory`() {
        assertEquals(CartId.of(identifier), conversionService.convert(identifier, CartId::class.java))
    }

    @Test
    fun `text converts to a typed value through a registered converter`() {
        assertEquals(CartId.of(identifier), conversionService.convert(identifier.toString(), CartId::class.java))
    }

    @Test
    fun `a value of another type converts to a typed value through a registered converter`() {
        assertEquals(Quantity.of(3), conversionService.convert(3L, Quantity::class.java))
    }

    @Test
    fun `a converted typed value keeps its invariant`() {
        assertThrows<ConversionFailedException> { conversionService.convert("not an email", Email::class.java) }
    }

    @Test
    fun `no value converts to no typed value`() {
        assertNull(conversionService.convert(null, CartId::class.java))
    }

    @Test
    fun `a typed value without a factory does not convert`() {
        assertFalse(conversionService.canConvert(String::class.java, Title::class.java))
    }

    @Test
    fun `a typed value does not convert to another typed value`() {
        assertFalse(conversionService.canConvert(CartId::class.java, OrderId::class.java))
    }
}
