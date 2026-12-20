package pro.vlprojects.semantic.type.simple.spring.data.mongodb.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class TypedMongoCustomConversionsTests {

    @Test
    fun `reads a typed value from a value of a document`() {
        assertTrue(Mapping.conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java))
    }

    @Test
    fun `writes a typed value through a converter of its own`() {
        val writeTarget = Mapping.conversions.getCustomWriteTarget(CartId::class.java)

        assertEquals(Any::class.java, writeTarget.orElseThrow())
    }

    @Test
    fun `holds a typed value as a simple type rather than an entity`() {
        assertTrue(Mapping.conversions.simpleTypeHolder.isSimpleType(CartId::class.java))
    }
}
