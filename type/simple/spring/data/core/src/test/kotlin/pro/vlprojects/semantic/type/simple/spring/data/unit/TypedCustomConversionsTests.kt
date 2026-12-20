package pro.vlprojects.semantic.type.simple.spring.data.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.convert.CustomConversions
import org.springframework.data.convert.CustomConversions.StoreConversions
import pro.vlprojects.semantic.type.simple.spring.data.TypedReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.TypedWritingConverter
import java.util.UUID

class TypedCustomConversionsTests {

    private val conversionService = DefaultConversionService()

    private val conversions = CustomConversions(
        StoreConversions.NONE,
        listOf(TypedReadingConverter { conversionService }, TypedWritingConverter()),
    )

    @Test
    fun `reads a typed value from a value of the store`() {
        assertTrue(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java))
    }

    @Test
    fun `writes a typed value to a value of the store`() {
        val writeTarget = conversions.getCustomWriteTarget(CartId::class.java)

        assertEquals(Any::class.java, writeTarget.orElseThrow())
    }

    @Test
    fun `holds a typed value as a simple type rather than an entity`() {
        assertTrue(conversions.simpleTypeHolder.isSimpleType(CartId::class.java))
    }
}
