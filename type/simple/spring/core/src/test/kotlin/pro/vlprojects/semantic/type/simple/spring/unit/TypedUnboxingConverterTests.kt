package pro.vlprojects.semantic.type.simple.spring.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.springframework.core.convert.converter.Converter
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class TypedUnboxingConverterTests {

    private val conversionService = DefaultConversionService()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    private val cartId = CartId.of(uuid)

    init {
        conversionService.addConverter(TypedUnboxingConverter { conversionService })
    }

    @Test
    fun `converts a typed value to its value`() {
        val value = conversionService.convert(cartId, UUID::class.java)

        assertEquals(uuid, value)
    }

    @Test
    fun `converts a typed value to text through a registered converter`() {
        val value = conversionService.convert(cartId, String::class.java)

        assertEquals(uuid.toString(), value)
    }

    @Test
    fun `converts a typed value to a value of another type through a registered converter`() {
        val value = conversionService.convert(Quantity.of(3), Long::class.javaObjectType)

        assertEquals(3L, value)
    }

    @Test
    fun `converts a typed value to text of its value whatever its toString`() {
        val value = conversionService.convert(Nickname("neo"), String::class.java)

        assertEquals("neo", value)
    }

    @Test
    fun `keeps a typed value where any object is expected`() {
        val value = conversionService.convert(cartId, Any::class.java)

        assertSame(cartId, value)
    }

    @Test
    fun `does not convert a typed value to another typed value`() {
        assertFalse(conversionService.canConvert(CartId::class.java, OrderId::class.java))
    }

    @Test
    fun `converts no typed value to no value`() {
        val value = conversionService.convert(null, String::class.java)

        assertNull(value)
    }

    @Test
    fun `does not convert a typed value to a type its value cannot be converted to`() {
        assertFalse(conversionService.canConvert(CartId::class.java, Int::class.javaObjectType))
    }

    @Test
    fun `converts a typed value to text with the converter registered for its value`() {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val dateToText = Converter<LocalDate, String>(formatter::format)
        conversionService.addConverter(LocalDate::class.java, String::class.java, dateToText)
        val birthday = Birthday.of(LocalDate.of(2026, 12, 8))

        val value = conversionService.convert(birthday, String::class.java)

        assertEquals("08.12.2026", value)
    }
}
