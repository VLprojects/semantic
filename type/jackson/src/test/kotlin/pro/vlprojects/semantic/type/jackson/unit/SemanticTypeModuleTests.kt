package pro.vlprojects.semantic.type.jackson.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.jackson.SemanticTypeModule
import tools.jackson.databind.exc.InvalidDefinitionException
import tools.jackson.databind.exc.InvalidFormatException
import tools.jackson.databind.exc.MismatchedInputException
import tools.jackson.databind.exc.ValueInstantiationException
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.util.UUID

class SemanticTypeModuleTests {

    private val mapper = JsonMapper.builder()
        .addModule(SemanticTypeModule())
        .build()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    private val cartId = CartId.of(uuid)

    private val email = Email.of("a@b.c")

    @Test
    fun `writes a typed string as the string`() {
        val json = email.let(mapper::writeValueAsString)

        assertEquals("\"a@b.c\"", json)
    }

    @Test
    fun `writes a typed number as the number`() {
        val json = Quantity.of(3).let(mapper::writeValueAsString)

        assertEquals("3", json)
    }

    @Test
    fun `writes a typed UUID as the string of it`() {
        val json = cartId.let(mapper::writeValueAsString)

        assertEquals("\"$uuid\"", json)
    }

    @Test
    fun `reads a typed string through its factory`() {
        val typed = mapper.readValue<Email>("\"a@b.c\"")

        assertEquals(email, typed)
    }

    @Test
    fun `reads a typed number through its factory`() {
        val typed = mapper.readValue<Quantity>("3")

        assertEquals(Quantity.of(3), typed)
    }

    @Test
    fun `reads a typed UUID through its factory`() {
        val typed = mapper.readValue<CartId>("\"$uuid\"")

        assertEquals(cartId, typed)
    }

    @Test
    fun `writes typed values inside a collection`() {
        val json = listOf(email).let(mapper::writeValueAsString)

        assertEquals("[\"a@b.c\"]", json)
    }

    @Test
    fun `reads typed values inside a collection`() {
        val typed = mapper.readValue<List<Email>>("[\"a@b.c\"]")

        assertEquals(listOf(email), typed)
    }

    @Test
    fun `writes a typed value as a key of a map`() {
        val json = mapOf(cartId to 2).let(mapper::writeValueAsString)

        assertEquals("{\"$uuid\":2}", json)
    }

    @Test
    fun `reads a typed value as a key of a map`() {
        val typed = mapper.readValue<Map<CartId, Int>>("{\"$uuid\":2}")

        assertEquals(mapOf(cartId to 2), typed)
    }

    @Test
    fun `writes a typed number as a key of a map`() {
        val json = mapOf(Quantity.of(3) to 2).let(mapper::writeValueAsString)

        assertEquals("{\"3\":2}", json)
    }

    @Test
    fun `reads a typed number as a key of a map`() {
        val typed = mapper.readValue<Map<Quantity, Int>>("{\"3\":2}")

        assertEquals(mapOf(Quantity.of(3) to 2), typed)
    }

    @Test
    fun `reads null as null`() {
        val typed = mapper.readValue<Email?>("null")

        assertEquals(null, typed)
    }

    @Test
    fun `refuses a value the type rejects`() {
        assertThrows<ValueInstantiationException> {
            mapper.readValue<Email>("\"abc\"")
        }
    }

    @Test
    fun `refuses a key the type rejects`() {
        assertThrows<InvalidFormatException> {
            mapper.readValue<Map<Email, Int>>("{\"abc\":2}")
        }
    }

    @Test
    fun `refuses a value of another JSON type`() {
        assertThrows<MismatchedInputException> {
            mapper.readValue<Quantity>("\"three\"")
        }
    }

    @Test
    fun `refuses a key the factory cannot convert`() {
        assertThrows<InvalidFormatException> {
            mapper.readValue<Map<Quantity, Int>>("{\"three\":2}")
        }
    }

    @Test
    fun `refuses a type that declares no factory`() {
        val failure = assertThrows<InvalidDefinitionException> {
            mapper.readValue<Nickname>("\"neo\"")
        }

        assertEquals("Typed has no declared factory, [type: ${Nickname::class.java.name}]", failure.originalMessage)
    }

    @Test
    fun `refuses a declared factory of another type`() {
        val failure = assertThrows<InvalidDefinitionException> {
            mapper.readValue<Login>("\"a@b.c\"")
        }
        val message = "Declared factory creates another type, " +
            "[type: ${Login::class.java.name}, factory: ${Email.Factory::class.java.name}]"

        assertEquals(message, failure.originalMessage)
    }

    @Test
    fun `refuses a key of a type that declares no factory`() {
        val failure = assertThrows<RuntimeException> {
            mapper.readValue<Map<Nickname, Int>>("{\"neo\":2}")
        }
        val messages = generateSequence<Throwable>(failure) { cause -> cause.cause }
            .map { cause -> cause.message }
            .toList()

        assertTrue("Typed has no declared factory, [type: ${Nickname::class.java.name}]" in messages)
    }

    @Test
    fun `is found among the modules on the classpath`() {
        val mapperWithFoundModules = JsonMapper.builder()
            .findAndAddModules()
            .build()
        val json = email.let(mapperWithFoundModules::writeValueAsString)

        assertEquals("\"a@b.c\"", json)
    }
}
