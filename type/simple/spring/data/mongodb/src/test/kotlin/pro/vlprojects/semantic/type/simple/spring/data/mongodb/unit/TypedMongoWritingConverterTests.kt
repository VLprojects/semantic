package pro.vlprojects.semantic.type.simple.spring.data.mongodb.unit

import org.bson.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoWritingConverter
import java.time.LocalDate
import java.util.UUID

class TypedMongoWritingConverterTests {

    private val cartId = CartId.of(UUID.randomUUID())

    private val deliveryDate = DeliveryDate.of(LocalDate.parse("2026-12-24"))

    private val document = Document()
        .also { document -> Mapping.converter.write(createCart(), document) }

    private val converter = TypedMongoWritingConverter { Mapping.converter }

    @Test
    fun `writes a typed identifier as the value it wraps`() {
        assertEquals(cartId.value, document["_id"])
    }

    @Test
    fun `writes a typed field as the value it wraps`() {
        assertEquals("buyer@example.com", document["owner"])
    }

    @Test
    fun `writes a typed date as a field of a date is written`() {
        val written = Mapping.converter.convertToMongoType(deliveryDate.value)

        assertEquals(written, document["deliveryDate"])
    }

    @Test
    fun `writes typed elements of a collection as the values they wrap`() {
        assertEquals(listOf("sku-1"), document["favourites"])
    }

    @Test
    fun `writes typed keys and values of a map as the values they wrap`() {
        assertEquals(Document("sku-1", 2), document["items"])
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
        val written = converter.convert(
            cartId,
            TypeDescriptor.valueOf(CartId::class.java),
            TypeDescriptor.valueOf(UUID::class.java),
        )

        assertEquals(cartId.value, written)
    }

    private fun createCart() = Cart(
        id = cartId,
        owner = Email.of("buyer@example.com"),
        items = mapOf(Sku.of("sku-1") to Quantity.of(2)),
        favourites = listOf(Sku.of("sku-1")),
        deliveryDate = deliveryDate,
    )
}
