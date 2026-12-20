package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import com.mongodb.client.model.Filters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.data.repository.findByIdOrNull
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration.Database.carts
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration.Database.template
import java.time.LocalDate
import java.util.Date
import java.util.UUID

class CartRepositoryTests {

    private val cartId = createCartId()

    private val owner = createOwner()

    @Test
    fun `a saved cart is found by an identifier parsed from text`() {
        val saved = carts.save(createCart())

        val found = cartId
            .toString()
            .let(CartId::parse)
            .let(carts::findByIdOrNull)

        assertEquals(saved, found)
    }

    @Test
    fun `a saved cart keeps typed values as the values they wrap`() {
        carts.save(createCart())

        val document = template
            .getCollection("cart")
            .find(Filters.eq("_id", cartId.value))
            .first()

        assertEquals(owner.value, document?.get("owner"))
        assertEquals(Date::class.java, document?.get("deliveryDate")?.javaClass)
    }

    @Test
    fun `carts are found by their owner`() {
        carts.save(createCart())
        carts.save(createCart(id = createCartId(), owner = createOwner()))

        val found = carts
            .findAllByOwner(owner)
            .map(Cart::id)

        assertEquals(listOf(cartId), found)
    }

    @Test
    fun `carts are found by any of their owners`() {
        val otherCartId = createCartId()
        val otherOwner = createOwner()
        carts.save(createCart())
        carts.save(createCart(id = otherCartId, owner = otherOwner))
        carts.save(createCart(id = createCartId(), owner = createOwner()))

        val found = carts
            .findAllByOwnerIn(listOf(owner, otherOwner))
            .map(Cart::id)
            .toSet()

        assertEquals(setOf(cartId, otherCartId), found)
    }

    @Test
    fun `a changed cart keeps its change`() {
        val saved = carts.save(createCart())
        val items = mapOf(Sku.of("sku-2") to Quantity.of(3))
        carts.save(saved.copy(items = items))

        val found = carts.findByIdOrNull(cartId)

        assertEquals(items, found?.items)
    }

    @Test
    fun `a deleted cart does not exist`() {
        carts.save(createCart())
        carts.deleteById(cartId)

        val exists = carts.existsById(cartId)

        assertFalse(exists)
    }

    @Test
    fun `a cart that is not saved does not exist`() {
        val exists = carts.existsById(cartId)

        assertFalse(exists)
    }

    private fun createCart(
        id: CartId = cartId,
        owner: Email = this.owner,
    ) = Cart(
        id = id,
        owner = owner,
        items = mapOf(Sku.of("sku-1") to Quantity.of(2)),
        favourites = listOf(Sku.of("sku-1")),
        deliveryDate = DeliveryDate.of(LocalDate.parse("2026-12-24")),
    )

    private fun createCartId() = CartId.of(UUID.randomUUID())

    private fun createOwner() = Email.of("buyer-${UUID.randomUUID()}@example.com")
}
