package pro.vlprojects.semantic.design.add.relation.unit.equivalence

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.relation.equivalence.Equivalence

class EquivalenceTests {

    @Test
    fun `values with one key are equivalent`() {
        val sameCurrency = Equivalence.by(Money::currency)

        assertTrue(sameCurrency(Money(100, "RUB"), Money(5, "RUB")))
        assertFalse(sameCurrency.isEquivalent(Money(100, "RUB"), Money(100, "USD")))
    }

    @Test
    fun `equality compares by equals`() {
        assertTrue(Equivalence.equality<Money>().isEquivalent(Money(1, "RUB"), Money(1, "RUB")))
    }

    @Test
    fun `identity tells apart equal instances`() {
        val identity = Equivalence.identity<Money>()
        val money = Money(1, "RUB")

        assertTrue(identity(money, money))
        assertFalse(identity(money, Money(1, "RUB")))
    }

    private data class Money(val amount: Int, val currency: String)
}
