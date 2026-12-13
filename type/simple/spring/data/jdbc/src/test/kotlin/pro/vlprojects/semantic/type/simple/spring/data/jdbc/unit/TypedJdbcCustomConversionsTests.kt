package pro.vlprojects.semantic.type.simple.spring.data.jdbc.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcWritingConverter
import java.util.UUID

class TypedJdbcCustomConversionsTests {

    private val conversionService = DefaultConversionService()

    private val conversions = listOf(
        TypedJdbcReadingConverter { conversionService },
        TypedJdbcWritingConverter { conversionService },
    ).let(::JdbcCustomConversions)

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
}
