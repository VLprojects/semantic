package pro.vlprojects.semantic.idiom.predicate.unit.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.and
import pro.vlprojects.semantic.idiom.predicate.not
import pro.vlprojects.semantic.idiom.predicate.on
import pro.vlprojects.semantic.idiom.predicate.or
import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.Never
import pro.vlprojects.semantic.idiom.predicate.xor

class StandardPredicateTests {

    private val isActive = Predicate.named("isActive", Predicate<Account> { account -> account.isActive })

    private val isVerified = Predicate.named("isVerified", Predicate<Account> { account -> account.isVerified })

    private val isPositive = Predicate.named("isPositive", Predicate<Int> { number -> number > 0 })

    @Test
    fun `the constants print their names`() {
        assertEquals("Always", Always.toString())
        assertEquals("Never", Never.toString())
    }

    @Test
    fun `a conjunction prints its operands joined with and`() {
        assertEquals("(isActive and isVerified)", (isActive and isVerified).toString())
    }

    @Test
    fun `a disjunction prints its operands joined with or`() {
        assertEquals("(isActive or isVerified)", (isActive or isVerified).toString())
    }

    @Test
    fun `an exclusive disjunction prints its operands joined with xor`() {
        assertEquals("(isActive xor isVerified)", (isActive xor isVerified).toString())
    }

    @Test
    fun `a negation prints its operand after the operator`() {
        assertEquals("!isActive", (!isActive).toString())
        assertEquals("!(isActive or isVerified)", Predicate.noneOf(isActive, isVerified).toString())
    }

    @Test
    fun `a projection prints the predicate over the property`() {
        assertEquals("isPositive(balance)", isPositive.on(Account::balance).toString())
    }

    @Test
    fun `an operand without a name prints as a lambda`() {
        val hasNoDebt = Predicate<Account> { account -> account.balance >= 0 }

        assertEquals("(isActive and <lambda>)", (isActive and hasNoDebt).toString())
    }

    @Test
    fun `predicates of the same structure are equal`() {
        assertEquals(!isActive, !isActive)
        assertEquals(isPositive.on(Account::balance), isPositive.on(Account::balance))
        assertEquals(isActive and isVerified, isActive and isVerified)
    }

    @Test
    fun `predicates of another structure are not equal`() {
        assertNotEquals(isActive and isVerified, isActive or isVerified)
        assertNotEquals(isActive or isVerified, isActive xor isVerified)
        assertNotEquals(Predicate.named("isActive", Predicate<Account> { true }), isActive)
    }

    private class Account(val balance: Int, val isActive: Boolean, val isVerified: Boolean)
}
