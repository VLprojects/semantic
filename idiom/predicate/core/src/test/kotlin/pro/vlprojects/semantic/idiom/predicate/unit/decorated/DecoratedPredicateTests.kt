package pro.vlprojects.semantic.idiom.predicate.unit.decorated

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.on

class DecoratedPredicateTests {

    private val isPositive = Predicate.named("isPositive", Predicate<Int> { number -> number > 0 })

    @Test
    fun `a named predicate prints its name`() {
        assertEquals("isPositive", isPositive.toString())
    }

    @Test
    fun `a projection prints the predicate over the property`() {
        assertEquals("isPositive(balance)", isPositive.on(Account::balance).toString())
    }

    @Test
    fun `a projection over a lambda prints it as unnamed`() {
        assertEquals("isPositive(<unnamed>)", isPositive.on { account: Account -> account.balance }.toString())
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

    private class Account(val balance: Int)
}
