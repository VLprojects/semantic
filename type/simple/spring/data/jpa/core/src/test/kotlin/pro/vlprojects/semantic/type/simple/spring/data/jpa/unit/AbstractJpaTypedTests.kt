package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.util.UUID

class AbstractJpaTypedTests {

    private val uuid = UUID.fromString("0b6d3c1e-5f0a-4a8e-9a43-2f6c1d7e8b90")

    @Test
    fun `typed values of one class with equal values are equal`() {
        assertEquals(CartId.of(this.uuid), CartId.parse(this.uuid.toString()))
        assertEquals(CartId.of(this.uuid).hashCode(), CartId.parse(this.uuid.toString()).hashCode())
    }

    @Test
    fun `typed values of one class with different values are not equal`() {
        assertNotEquals(CartId.of(this.uuid), CartId.of(UUID.randomUUID()))
    }

    @Test
    fun `typed values of different classes with an equal value are not equal`() {
        assertNotEquals(CartId.of(this.uuid), OrderId.of(this.uuid))
    }

    @Test
    fun `a typed value is not equal to the value it holds`() {
        assertNotEquals(this.uuid, CartId.of(this.uuid))
    }

    @Test
    fun `a typed value is written as the value it holds`() {
        assertEquals(this.uuid.toString(), CartId.of(this.uuid).toString())
    }

    @Test
    fun `a typed value keeps its value through java serialization`() {
        val cartId = CartId.of(this.uuid)

        assertEquals(cartId, cartId.let(::serializeAndBack))
    }

    private fun serializeAndBack(value: Any): Any {
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { output -> output.writeObject(value) }

        return bytes
            .toByteArray()
            .let(::ByteArrayInputStream)
            .let(::ObjectInputStream)
            .use(ObjectInputStream::readObject)
    }
}
