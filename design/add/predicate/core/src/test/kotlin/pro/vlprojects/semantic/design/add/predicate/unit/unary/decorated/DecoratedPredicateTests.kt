package pro.vlprojects.semantic.design.add.predicate.unit.unary.decorated

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.on

class DecoratedPredicateTests {

    private val isPositive = Predicate.named("isPositive", Predicate<Int> { number -> number > 0 })

    @Test
    fun `a named predicate prints its name and what it holds`() {
        val isEven = Predicate.named("isEven", Predicate<Int> { number -> number % 2 == 0 })

        assertEquals("isPositive predicate [lambda]", isPositive.toString())
        assertEquals(
            "isEligible predicate [isPositive and isEven]",
            Predicate.named("isEligible", isPositive and isEven).toString(),
        )
    }

    @Test
    fun `a projection prints the property before the predicate`() {
        assertEquals("unnamed predicate [balance isPositive]", isPositive.on(Account::balance).toString())
    }

    @Test
    fun `a projection over a lambda prints it as unnamed`() {
        assertEquals(
            "unnamed predicate [unnamed isPositive]",
            isPositive.on { account: Account ->
                account.balance
            }.toString(),
        )
    }

    @Test
    fun `a projection of the same predicate over the same property is equal`() {
        assertEquals(isPositive.on(Account::balance), isPositive.on(Account::balance))
    }

    @Test
    fun `named predicates are equal only with the same name over the same predicate`() {
        val isNotZero = Predicate<Int> { number -> number != 0 }

        assertEquals(Predicate.named("isNotZero", isNotZero), Predicate.named("isNotZero", isNotZero))
        assertNotEquals(Predicate.named("isNonZero", isNotZero), Predicate.named("isNotZero", isNotZero))
        assertNotEquals(Predicate.named("isPositive", Predicate<Int> { number -> number > 0 }), isPositive)
    }

    @Test
    fun `projections are equal only of the same predicate over the same selector`() {
        val selectBalance = { account: Account -> account.balance }

        assertEquals(isPositive.on(Account::balance).hashCode(), isPositive.on(Account::balance).hashCode())
        assertEquals(isPositive.on(selectBalance), isPositive.on(selectBalance))
        assertNotEquals(isPositive.on(Account::balance), isPositive.on(Account::limit))
        assertNotEquals(isPositive.on(Account::balance), Predicate.equalTo(1).on(Account::balance))
        assertNotEquals(isPositive.on(selectBalance), isPositive.on { account: Account -> account.balance })
    }

    @Test
    fun `a projection selects the property on every evaluation`() {
        val hasPositiveBalance = isPositive.on(Account::balance)

        assertTrue(hasPositiveBalance.evaluate(Account(balance = 1)))
        assertFalse(hasPositiveBalance.evaluate(Account(balance = -1)))
    }

    @Test
    fun `a named predicate evaluates what it holds and is equal by name and predicate`() {
        val isRub = Predicate.named("isRub", Predicate.equalTo<String?>("RUB"))

        assertTrue(isRub.evaluate("RUB"))
        assertFalse(isRub.evaluate(null))
        assertEquals(Predicate.named("isRub", Predicate.equalTo<String?>("RUB")).hashCode(), isRub.hashCode())
        assertNotEquals(Predicate.equalTo<String?>("RUB"), isRub)
    }

    @Test
    fun `a named predicate over a predicate of a class prints its string`() {
        assertEquals("isPositive predicate [positive]", Predicate.named("isPositive", IsPositive).toString())
    }

    @Test
    fun `a named predicate over a projection prints the projection`() {
        assertEquals(
            "hasMoney predicate [balance isPositive]",
            Predicate.named("hasMoney", isPositive.on(Account::balance)).toString(),
        )
    }

    private object IsPositive : Predicate<Int> {
        override fun evaluate(target: Int): Boolean = target > 0

        override fun toString(): String = "positive"
    }

    private class Account(val balance: Int, val limit: Int = 0)
}
