package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.data.repository.findByIdOrNull
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class PurchaseRepositoryTests {

    private val purchaseId = PurchaseId.of(sequence.incrementAndGet())

    private val cartId = CartId.of(UUID.randomUUID())

    private val paidAt = Instant
        .now()
        .truncatedTo(ChronoUnit.MICROS)
        .let(PaymentTime::of)

    @Test
    fun `a saved purchase is found by an identifier parsed from text`() {
        val saved = purchases.save(Purchase(purchaseId, cartId, Email.of("buyer@example.com"), paidAt))

        val found = purchaseId
            .toString()
            .let(PurchaseId::parse)
            .let(purchases::findByIdOrNull)

        assertEquals(saved, found)
    }

    @Test
    fun `purchases are found by the cart they refer to`() {
        val otherPurchaseId = PurchaseId.of(sequence.incrementAndGet())
        purchases.save(Purchase(purchaseId, cartId, null, paidAt))
        purchases.save(Purchase(otherPurchaseId, CartId.of(UUID.randomUUID()), null, paidAt))

        val found = purchases
            .findAllByCartId(cartId)
            .map(Purchase::id)

        assertEquals(listOf(purchaseId), found)
    }

    @Test
    fun `a purchase without an email keeps no email`() {
        purchases.save(Purchase(purchaseId, cartId, null, paidAt))

        val found = purchases.findByIdOrNull(purchaseId)

        assertNull(found?.email)
    }

    @Test
    fun `a purchase that is not saved does not exist`() {
        val exists = purchases.existsById(purchaseId)

        assertFalse(exists)
    }

    companion object {

        private val sequence = AtomicLong()

        private val context = AnnotationConfigApplicationContext(JdbcConfiguration::class.java)

        private val purchases = context.getBean(PurchaseRepository::class.java)

        @JvmStatic
        @AfterAll
        fun closeContext() = context.close()
    }
}
