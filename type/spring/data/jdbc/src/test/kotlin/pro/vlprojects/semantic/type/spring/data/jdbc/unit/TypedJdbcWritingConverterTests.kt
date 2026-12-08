package pro.vlprojects.semantic.type.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import org.springframework.data.jdbc.core.mapping.JdbcValue
import org.springframework.data.jdbc.support.JdbcUtil
import pro.vlprojects.semantic.type.spring.data.jdbc.TypedJdbcWritingConverter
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
