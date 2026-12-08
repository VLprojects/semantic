package pro.vlprojects.semantic.type.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import pro.vlprojects.semantic.type.spring.data.jdbc.TypedJdbcReadingConverter
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

class TypedJdbcReadingConverterTests {

    private val conversionService = DefaultConversionService()
        .apply(JdbcCustomConversions()::registerConvertersIn)

    private val converter = TypedJdbcReadingConverter { conversionService }

    @Test
    fun `reads a typed value from the value it wraps`() {
        val value = UUID.randomUUID()

        val read = convert(value, CartId::class.java)

        assertEquals(CartId.of(value), read)
    }

    @Test
    fun `reads a typed instant from a timestamp`() {
        val value = Instant.parse("2026-12-08T10:15:30Z")

        val read = convert(Timestamp.from(value), PaymentTime::class.java)

        assertEquals(PaymentTime.of(value), read)
    }

    @Test
    fun `reads a typed long from an integer`() {
        val read = convert(42, PurchaseId::class.java)

        assertEquals(PurchaseId.of(42), read)
    }

    private fun convert(source: Any, targetClass: Class<*>) = converter.convert(
        source,
        TypeDescriptor.valueOf(source.javaClass),
        TypeDescriptor.valueOf(targetClass),
    )
}
