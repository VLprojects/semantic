package pro.vlprojects.semantic.type.simple.jackson.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.jackson.SemanticTypeModule
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import tools.jackson.module.kotlin.readValue
import java.util.UUID

class SemanticTypeModuleWithKotlinModuleTests {

    private val mapper = JsonMapper.builder()
        .addModule(SemanticTypeModule())
        .addModule(KotlinModule.Builder().build())
        .build()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    private val cartId = CartId.of(uuid)

    private val cart = Cart(cartId, Email.of("a@b.c"), mapOf(cartId to Quantity.of(2)))

    private val json = "{\"id\":\"$uuid\",\"owner\":\"a@b.c\",\"items\":{\"$uuid\":2}}"

    @Test
    fun `writes typed fields of an object as their values`() {
        val written = cart.let(mapper::writeValueAsString)

        assertEquals(json, written)
    }

    @Test
    fun `reads typed fields of an object through their factories`() {
        val read = mapper.readValue<Cart>(json)

        assertEquals(cart, read)
    }

    @Test
    fun `writes a null typed field as null`() {
        val written = cart
            .copy(owner = null)
            .let(mapper::writeValueAsString)

        assertEquals("{\"id\":\"$uuid\",\"owner\":null,\"items\":{\"$uuid\":2}}", written)
    }

    @Test
    fun `reads a null typed field as null`() {
        val read = mapper.readValue<Cart>("{\"id\":\"$uuid\",\"owner\":null,\"items\":{}}")

        assertEquals(null, read.owner)
    }
}
