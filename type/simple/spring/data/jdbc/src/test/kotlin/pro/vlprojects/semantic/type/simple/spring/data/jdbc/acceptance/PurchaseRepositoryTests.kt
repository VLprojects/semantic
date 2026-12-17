package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.data.jdbc.core.mapping.AggregateReference
import org.springframework.data.repository.findByIdOrNull
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class PurchaseRepositoryTests {

    private val purchaseId = createPurchaseId()

    private val cartId = createCartId()

    private val customerId = CustomerId.of(UUID.randomUUID())

    private val email = Email.of("buyer-${UUID.randomUUID()}@example.com")

    private val paidAt = Instant
        .now()
        .truncatedTo(ChronoUnit.MICROS)
        .let(PaymentTime::of)

    @Test
    fun `a saved purchase is found by an identifier parsed from text`() {
        val saved = purchases.save(createPurchase(email = email))

        val found = purchaseId
            .toString()
            .let(PurchaseId::parse)
            .let(purchases::findByIdOrNull)

        assertEquals(saved, found)
    }

    @Test
    fun `a purchase refers to its customer by a typed identifier`() {
        purchases.save(createPurchase())

        val found = purchases.findByIdOrNull(purchaseId)

        assertEquals(AggregateReference.to<Customer, CustomerId>(customerId), found?.customerId)
    }

    @Test
    fun `purchases are found by their identifiers`() {
        val otherPurchaseId = createPurchaseId()
        purchases.save(createPurchase())
        purchases.save(createPurchase(id = otherPurchaseId))

        val found = purchases
            .findAllById(listOf(purchaseId, otherPurchaseId))
            .map(Purchase::id)
            .toSet()

        assertEquals(setOf(purchaseId, otherPurchaseId), found)
    }

    @Test
    fun `purchases are found by the cart they refer to`() {
        purchases.save(createPurchase())
        purchases.save(createPurchase(id = createPurchaseId(), cartId = createCartId()))

        val found = purchases
            .findAllByCartId(cartId)
            .map(Purchase::id)

        assertEquals(listOf(purchaseId), found)
    }

    @Test
    fun `purchases are found by any of the carts they refer to`() {
        val otherPurchaseId = createPurchaseId()
        val otherCartId = createCartId()
        purchases.save(createPurchase())
        purchases.save(createPurchase(id = otherPurchaseId, cartId = otherCartId))
        purchases.save(createPurchase(id = createPurchaseId(), cartId = createCartId()))

        val found = purchases
            .findAllByCartIdIn(listOf(cartId, otherCartId))
            .map(Purchase::id)
            .toSet()

        assertEquals(setOf(purchaseId, otherPurchaseId), found)
    }

    @Test
    fun `purchases are found by an email in a query of their own`() {
        purchases.save(createPurchase(email = email))
        purchases.save(createPurchase(id = createPurchaseId()))

        val found = purchases
            .findAllWithEmail(email)
            .map(Purchase::id)

        assertEquals(listOf(purchaseId), found)
    }

    @Test
    fun `a changed purchase keeps its change`() {
        val saved = purchases.save(createPurchase())
        purchases.save(saved.copy(email = email))

        val found = purchases.findByIdOrNull(purchaseId)

        assertEquals(email, found?.email)
    }

    @Test
    fun `a purchase without an email keeps no email`() {
        purchases.save(createPurchase())

        val found = purchases.findByIdOrNull(purchaseId)

        assertNull(found?.email)
    }

    @Test
    fun `a deleted purchase does not exist`() {
        purchases.save(createPurchase())
        purchases.deleteById(purchaseId)

        val exists = purchases.existsById(purchaseId)

        assertFalse(exists)
    }

    @Test
    fun `a purchase that is not saved does not exist`() {
        val exists = purchases.existsById(purchaseId)

        assertFalse(exists)
    }

    private fun createPurchase(
        id: PurchaseId = purchaseId,
        cartId: CartId = this.cartId,
        email: Email? = null,
    ) = Purchase(
        id = id,
        cartId = cartId,
        customerId = AggregateReference.to(customerId),
        email = email,
        paidAt = paidAt,
    )

    companion object {

        private val sequence = AtomicLong()

        private val context = AnnotationConfigApplicationContext(JdbcConfiguration::class.java)

        private val purchases = context.getBean(PurchaseRepository::class.java)

        private fun createPurchaseId() = PurchaseId.of(sequence.incrementAndGet())

        private fun createCartId() = CartId.of(UUID.randomUUID())

        @JvmStatic
        @AfterAll
        fun closeContext() = context.close()
    }
}
