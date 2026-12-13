package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.simple.spring.data.jpa.integration.Database.runInTransaction
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class AbstractJpaTypedTests {

    private val cartId = CartId.of(UUID.randomUUID())

    private val sourceCartId = CartId.of(UUID.randomUUID())

    private val purchaseId = PurchaseId.of(sequence.incrementAndGet())

    private val email = Email.of("a@b.c")

    @Test
    fun `the schema names typed columns after their fields`() {
        assertEquals(setOf("id", "email", "value", "unit"), selectColumns("cart"))
        assertEquals(setOf("id", "cart_id", "previous_cart_id", "source_cart"), selectColumns("purchase"))
        assertEquals(setOf("id", "cart_id"), selectColumns("refund"))
        assertEquals(setOf("cart_id", "value"), selectColumns("cart_recipients"))
        assertEquals(setOf("purchase_id", "value"), selectColumns("purchase_related_cart_ids"))
        assertEquals(setOf("id", "cart_id"), selectColumns("cart_item"))
        assertEquals(setOf("wishlist_id", "carts_id"), selectColumns("wishlist_cart"))
        assertEquals(setOf("coupon_id", "carts_id"), selectColumns("coupon_cart"))
        assertEquals(setOf("id", "cart_id"), selectColumns("invoice"))
    }

    @Test
    fun `an entity is found by a key made from its value`() {
        runInTransaction { persist(Cart(cartId, email, Measure(BigDecimal.ONE, "kg"), setOf(email))) }

        val found = runInTransaction { find(Cart::class.java, CartId.of(cartId.value)) }

        assertEquals(cartId, found.id)
        assertEquals(email, found.email)
        assertEquals(setOf(email), found.recipients)
    }

    @Test
    fun `an entity is found by a key parsed from text and keeps its references`() {
        runInTransaction { persist(Purchase(purchaseId, cartId, null, sourceCartId, listOf(sourceCartId))) }

        val found = runInTransaction { find(Purchase::class.java, PurchaseId.parse(purchaseId.toString())) }

        assertEquals(cartId, found.cartId)
        assertNull(found.previousCartId)
        assertEquals(sourceCartId, found.sourceCartId)
        assertEquals(listOf(sourceCartId), found.relatedCartIds)
    }

    @Test
    fun `an entity refers to an entity with a typed key`() {
        val cart = createCart()
        runInTransaction {
            persist(cart)
            persist(CartItem(purchaseId, cart))
        }

        val found = runInTransaction { find(CartItem::class.java, purchaseId) }

        assertEquals(cartId, found.cart.id)
    }

    @Test
    fun `the inverse side of a relation loads the entities that refer to a typed key`() {
        val cart = createCart()
        runInTransaction {
            persist(cart)
            persist(CartItem(purchaseId, cart))
        }

        val itemIds = runInTransaction {
            find(Cart::class.java, cartId)
                .items
                .map(CartItem::id)
        }

        assertEquals(listOf(purchaseId), itemIds)
    }

    @Test
    fun `relations through join tables load the entities with typed keys`() {
        val cart = createCart()
        runInTransaction {
            persist(cart)
            persist(Wishlist(purchaseId, listOf(cart)))
            persist(Coupon(purchaseId, setOf(cart)))
            persist(Invoice(purchaseId, cart))
        }

        val cartIds = runInTransaction {
            listOf(
                find(Wishlist::class.java, purchaseId).carts.single().id,
                find(Coupon::class.java, purchaseId).carts.single().id,
                find(Invoice::class.java, purchaseId).cart.id,
            )
        }

        assertEquals(listOf(cartId, cartId, cartId), cartIds)
    }

    @Test
    fun `an entity with late initialized typed fields keeps them`() {
        runInTransaction { persist(Refund.of(purchaseId, cartId)) }

        val found = runInTransaction { find(Refund::class.java, purchaseId) }

        assertEquals(cartId, found.cartId)
    }

    @Test
    fun `a query selects entities by a typed reference`() {
        runInTransaction { persist(Purchase(purchaseId, cartId, sourceCartId, sourceCartId, emptyList())) }

        val found = runInTransaction {
            createQuery("select p from Purchase p where p.cartId = :cartId", Purchase::class.java)
                .setParameter("cartId", cartId)
                .resultList
                .map(Purchase::id)
        }

        assertEquals(listOf(purchaseId), found)
    }

    private fun createCart() = Cart(cartId, email, Measure(BigDecimal.ONE, "kg"), emptySet())

    private fun selectColumns(table: String) = runInTransaction {
        createNativeQuery(
            "select column_name from information_schema.columns where table_name = :table",
            String::class.java,
        )
            .setParameter("table", table)
            .resultList
            .toSet()
    }

    companion object {

        private val sequence = AtomicLong()
    }
}
