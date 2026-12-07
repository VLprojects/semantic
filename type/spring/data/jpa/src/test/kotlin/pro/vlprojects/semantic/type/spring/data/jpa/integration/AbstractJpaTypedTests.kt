package pro.vlprojects.semantic.type.spring.data.jpa.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.type.spring.data.jpa.integration.Database.runInTransaction
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class AbstractJpaTypedTests {

    private val cartId = CartId.of(UUID.randomUUID())

    private val receiptId = ReceiptId.of(sequence.incrementAndGet())

    @Test
    fun `an entity is found by a key made from its value`() {
        runInTransaction { persist(Cart(cartId)) }

        val found = runInTransaction { find(Cart::class.java, CartId.of(cartId.value)) }

        assertEquals(cartId, found.identifier)
    }

    @Test
    fun `an entity is found by a key parsed from text`() {
        runInTransaction { persist(Receipt(receiptId)) }

        val found = runInTransaction { find(Receipt::class.java, ReceiptId.parse(receiptId.toString())) }

        assertEquals(receiptId, found.identifier)
    }

    @Test
    fun `the key is stored in the value column by default`() {
        runInTransaction { persist(Receipt(receiptId)) }

        val stored = runInTransaction {
            createNativeQuery("select value from receipt where value = :value", Long::class.java)
                .setParameter("value", receiptId.value)
                .singleResult
        }

        assertEquals(receiptId.value, stored)
    }

    @Test
    fun `the key is stored in the column an attribute override names`() {
        runInTransaction { persist(Cart(cartId)) }

        val stored = runInTransaction {
            createNativeQuery("select id from cart where id = :id", UUID::class.java)
                .setParameter("id", cartId.value)
                .singleResult
        }

        assertEquals(cartId.value, stored)
    }

    companion object {

        private val sequence = AtomicLong()
    }
}
