package pro.vlprojects.semantic.type.simple.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcReadingConverter
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

class TypedJdbcReadingConverterTests {

    private val conversionService: DefaultConversionService = DefaultConversionService()
        .apply(JdbcCustomConversions()::registerConvertersIn)

    private val converter = TypedJdbcReadingConverter { conversionService }
        .also(conversionService::addConverter)

    @Test
    fun `reads a typed value from the value it wraps`() {
        val value = UUID.randomUUID()

        val read = conversionService.convert(value, CartId::class.java)

        assertEquals(CartId.of(value), read)
    }

    @Test
    fun `reads a typed instant from a timestamp`() {
        val value = Instant.parse("2026-12-08T10:15:30Z")

        val read = conversionService.convert(Timestamp.from(value), PaymentTime::class.java)

        assertEquals(PaymentTime.of(value), read)
    }

    @Test
    fun `reads a typed long from an integer`() {
        val read = conversionService.convert(42, PurchaseId::class.java)

        assertEquals(PurchaseId.of(42), read)
    }

    @Test
    fun `fails to read a value the type rejects`() {
        assertThrows<ConversionFailedException> { conversionService.convert("not an email", Email::class.java) }
    }

    @Test
    fun `does not read a typed value without a declared factory`() {
        val matches = converter.matches(
            TypeDescriptor.valueOf(String::class.java),
            TypeDescriptor.valueOf(Nickname::class.java),
        )

        assertFalse(matches)
    }

    @Test
    fun `does not read a typed value from another typed value`() {
        val matches = converter.matches(
            TypeDescriptor.valueOf(PurchaseId::class.java),
            TypeDescriptor.valueOf(CartId::class.java),
        )

        assertFalse(matches)
    }
}
