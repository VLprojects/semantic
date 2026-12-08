package pro.vlprojects.semantic.type.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import pro.vlprojects.semantic.type.spring.data.jdbc.TypedJdbcConverters
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

class TypedJdbcConvertersTests {

    private val conversions = TypedJdbcConverters
        .getConvertersToRegister()
        .let(::JdbcCustomConversions)

    private val conversionService = DefaultConversionService()
        .apply(conversions::registerConvertersIn)

    @Test
    fun `reads a typed value from a value of a column`() {
        assertTrue(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java))
    }

    @Test
    fun `writes a typed value through a converter of its own`() {
        val writeTarget = conversions.getCustomWriteTarget(CartId::class.java)

        assertEquals(Any::class.java, writeTarget.orElseThrow())
    }

    @Test
    fun `holds a typed value as a simple type rather than an entity`() {
        assertTrue(conversions.simpleTypeHolder.isSimpleType(CartId::class.java))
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
}
