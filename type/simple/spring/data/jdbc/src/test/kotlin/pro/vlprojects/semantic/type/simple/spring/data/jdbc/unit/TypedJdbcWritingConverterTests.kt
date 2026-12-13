package pro.vlprojects.semantic.type.simple.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import org.springframework.data.jdbc.core.mapping.JdbcValue
import org.springframework.data.jdbc.support.JdbcUtil
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcWritingConverter
import java.sql.JDBCType
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

class TypedJdbcWritingConverterTests {

    private val conversionService = DefaultConversionService()
        .apply(JdbcCustomConversions()::registerConvertersIn)

    private val converter = TypedJdbcWritingConverter { conversionService }

    @Test
    fun `writes a typed value as the value it wraps with the column type of that value`() {
        val value = UUID.randomUUID()

        val written = convert(CartId.of(value), Any::class.java)

        assertEquals(JdbcValue.of(value, JdbcUtil.targetSqlTypeFor(UUID::class.java)), written)
    }

    @Test
    fun `writes a typed instant as a timestamp`() {
        val value = Instant.parse("2026-12-08T10:15:30Z")

        val written = convert(PaymentTime.of(value), Any::class.java)

        assertEquals(JdbcValue.of(Timestamp.from(value), JDBCType.TIMESTAMP), written)
    }

    @Test
    fun `writes a typed text with the column type of text`() {
        val written = convert(Email.of("buyer@example.com"), Any::class.java)

        assertEquals(JdbcValue.of("buyer@example.com", JdbcUtil.targetSqlTypeFor(String::class.java)), written)
    }

    @Test
    fun `writes a typed long with the column type of a long`() {
        val written = convert(PurchaseId.of(42), Any::class.java)

        assertEquals(JdbcValue.of(42L, JdbcUtil.targetSqlTypeFor(Long::class.javaObjectType)), written)
    }

    @Test
    fun `writes a typed value where any object is asked`() {
        val matches = converter.matches(
            TypeDescriptor.valueOf(CartId::class.java),
            TypeDescriptor.valueOf(Any::class.java),
        )

        assertTrue(matches)
    }

    @Test
    fun `leaves a target of another type to the converters of the store`() {
        val matches = converter.matches(
            TypeDescriptor.valueOf(CartId::class.java),
            TypeDescriptor.valueOf(String::class.java),
        )

        assertFalse(matches)
    }

    @Test
    fun `writes a typed value as the value it wraps where the type of that value is asked`() {
        val value = UUID.randomUUID()

        val written = convert(CartId.of(value), UUID::class.java)

        assertEquals(value, written)
    }

    @Test
    fun `writes no value for no typed value`() {
        val written = converter.convert(
            null,
            TypeDescriptor.valueOf(CartId::class.java),
            TypeDescriptor.valueOf(Any::class.java),
        )

        assertNull(written)
    }

    private fun convert(source: Any, targetClass: Class<*>) = converter.convert(
        source,
        TypeDescriptor.valueOf(source.javaClass),
        TypeDescriptor.valueOf(targetClass),
    )
}
