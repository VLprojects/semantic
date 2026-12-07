package pro.vlprojects.semantic.type.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.spring.addTypedConverters
import java.util.UUID

class TypedToValueConverterTests {

    private val conversionService = DefaultConversionService().apply { addTypedConverters() }

    private val identifier = UUID.randomUUID()

    @Test
    fun `a typed value converts to its value`() {
        assertEquals(identifier, conversionService.convert(CartId.of(identifier), UUID::class.java))
    }

    @Test
    fun `a typed value converts to text through a registered converter`() {
        assertEquals(identifier.toString(), conversionService.convert(CartId.of(identifier), String::class.java))
    }

    @Test
    fun `a typed value converts to a value of another type through a registered converter`() {
        assertEquals(3L, conversionService.convert(Quantity.of(3), Long::class.javaObjectType))
    }

    @Test
    fun `a typed value stays itself where any object is expected`() {
        val cartId = CartId.of(identifier)

        assertSame(cartId, conversionService.convert(cartId, Any::class.java))
    }
}
