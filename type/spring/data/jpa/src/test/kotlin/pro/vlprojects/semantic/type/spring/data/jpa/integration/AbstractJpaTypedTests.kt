package pro.vlprojects.semantic.type.spring.data.jpa.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.spring.data.jpa.integration.Database.runInTransaction
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class AbstractJpaTypedTests {

    private val cartId = CartId.of(UUID.randomUUID())

    private val purchaseId = PurchaseId.of(sequence.incrementAndGet())

    @Test
    fun `a typed column is named after the field that holds it`() {
        assertEquals(setOf("id", "email", "value", "unit"), selectColumns("cart"))
    }

    @Test
    fun `a typed column of a reference is named after the field in snake case unless overridden`() {
        assertEquals(setOf("id", "cart_id", "source_cart"), selectColumns("purchase"))
    }

    @Test
    fun `a typed column of a late initialized field is named after the field`() {
        assertEquals(setOf("id", "cart_id"), selectColumns("refund"))
    }

    @Test
    fun `an entity with late initialized typed fields keeps them`() {
        runInTransaction { persist(Refund.of(purchaseId, cartId)) }

        val found = runInTransaction { find(Refund::class.java, purchaseId) }

        assertEquals(cartId, found.cartId)
    }

    @Test
    fun `an entity is found by a key made from its value`() {
        runInTransaction { persist(Cart(cartId, Email.of("a@b.c"), Measure(BigDecimal.ONE, "kg"))) }

        val found = runInTransaction { find(Cart::class.java, CartId.of(cartId.value)) }

        assertEquals(cartId, found.id)
        assertEquals(Email.of("a@b.c"), found.email)
    }

    @Test
    fun `an entity keeps the references it holds`() {
        val sourceCartId = CartId.of(UUID.randomUUID())
        runInTransaction { persist(Purchase(purchaseId, cartId, sourceCartId)) }

        val found = runInTransaction { find(Purchase::class.java, PurchaseId.parse(purchaseId.toString())) }

        assertEquals(cartId, found.cartId)
        assertEquals(sourceCartId, found.sourceCartId)
    }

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
