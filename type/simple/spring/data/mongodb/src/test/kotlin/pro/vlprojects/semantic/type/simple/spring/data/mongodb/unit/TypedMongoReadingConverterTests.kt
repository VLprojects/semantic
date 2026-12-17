package pro.vlprojects.semantic.type.simple.spring.data.mongodb.unit

import org.bson.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoReadingConverter
import java.time.LocalDate
import java.util.UUID

class TypedMongoReadingConverterTests {

    private val conversionService = Mapping.converter.conversionService

    @Test
    fun `reads a written cart back through the declared factories`() {
        val cart = Cart(
            id = CartId.of(UUID.randomUUID()),
            owner = Email.of("buyer@example.com"),
            items = mapOf(Sku.of("sku-1") to Quantity.of(2)),
            favourites = listOf(Sku.of("sku-1")),
            deliveryDate = DeliveryDate.of(LocalDate.parse("2026-12-24")),
        )
        val document = Document()
            .also { document -> Mapping.converter.write(cart, document) }

        val read = Mapping.converter.read(Cart::class.java, document)

        assertEquals(cart, read)
    }

    @Test
    fun `reads a typed value from a value of another type the factory takes`() {
        val read = conversionService.convert(2L, Quantity::class.java)

        assertEquals(Quantity.of(2), read)
    }

    @Test
    fun `fails to read a value the type rejects`() {
        assertThrows<ConversionFailedException> { conversionService.convert("buyer", Email::class.java) }
    }

    @Test
    fun `leaves a typed value without a declared factory`() {
        val matches = TypedMongoReadingConverter { conversionService }.matches(
            TypeDescriptor.valueOf(String::class.java),
            TypeDescriptor.valueOf(Nickname::class.java),
        )

        assertFalse(matches)
    }
}
