package pro.vlprojects.semantic.type.simple.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter

class TypedConversionTests {

    private val conversionService = DefaultConversionService()

    private val text = "0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a"

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })
        conversionService.addConverter(TypedUnboxingConverter { conversionService })
    }

    @Test
    fun `converts text to a typed value and back`() {
        val cartId = conversionService.convert(text, CartId::class.java)

        val value = conversionService.convert(cartId, String::class.java)

        assertEquals(text, value)
    }

    @Test
    fun `does not convert a typed value to another typed value through its value`() {
        assertFalse(conversionService.canConvert(CartId::class.java, OrderId::class.java))
    }
}
