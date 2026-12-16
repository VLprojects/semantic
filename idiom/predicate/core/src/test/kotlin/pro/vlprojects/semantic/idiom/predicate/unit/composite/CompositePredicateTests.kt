package pro.vlprojects.semantic.idiom.predicate.unit.composite

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.and
import pro.vlprojects.semantic.idiom.predicate.composite.CompositePredicate
import pro.vlprojects.semantic.idiom.predicate.not
import pro.vlprojects.semantic.idiom.predicate.or
import pro.vlprojects.semantic.idiom.predicate.xor

class CompositePredicateTests {

    private val isActive = Predicate.named("isActive", Predicate<Account> { account -> account.isActive })

    private val isVerified = Predicate.named("isVerified", Predicate<Account> { account -> account.isVerified })

    @Test
    fun `a conjunction prints its operands joined with and`() {
        assertEquals("predicate[unnamed][isActive and isVerified]", (isActive and isVerified).toString())
    }

    @Test
    fun `a disjunction prints its operands joined with or`() {
        assertEquals("predicate[unnamed][isActive or isVerified]", (isActive or isVerified).toString())
    }

    @Test
    fun `an exclusive disjunction prints its operands joined with xor`() {
        assertEquals("predicate[unnamed][isActive xor isVerified]", (isActive xor isVerified).toString())
    }

    @Test
    fun `a negation prints not before its operand`() {
        assertEquals("predicate[unnamed][not isActive]", (!isActive).toString())
        assertEquals(
            "predicate[unnamed][not (isActive or isVerified)]",
            Predicate.noneOf(isActive, isVerified).toString(),
        )
    }

    @Test
    fun `an operand without a name prints as unnamed`() {
        val isOpen = Predicate<Account> { account -> account.isActive }

        assertEquals("predicate[unnamed][isActive and unnamed]", (isActive and isOpen).toString())
    }

    @Test
    fun `connectives of the same operands are equal whatever their order`() {
        assertEquals(isActive and isVerified, isVerified and isActive)
        assertEquals(isActive or isVerified, isVerified or isActive)
        assertEquals(isActive xor isVerified, isVerified xor isActive)
        assertEquals(!isActive, !isActive)
    }

    @Test
    fun `a chain of and equals all of its operands`() {
        val isOpen = Predicate.named("isOpen", Predicate<Account> { account -> account.isActive })

        assertEquals(Predicate.allOf(isActive, isVerified, isOpen), isActive and (isVerified and isOpen))
    }

    @Test
    fun `different connectives of the same operands are not equal`() {
        assertNotEquals(isActive and isVerified, isActive or isVerified)
        assertNotEquals(isActive or isVerified, isActive xor isVerified)
    }

    @Test
    fun `every connective gives its operands`() {
        assertEquals(listOf(isActive, isVerified), ((isActive and isVerified) as CompositePredicate<Account>).operands)
        assertEquals(listOf(isActive, isVerified), ((isActive or isVerified) as CompositePredicate<Account>).operands)
        assertEquals(listOf(isActive, isVerified), ((isActive xor isVerified) as CompositePredicate<Account>).operands)
        assertEquals(listOf(isActive), ((!isActive) as CompositePredicate<Account>).operands)
    }

    private class Account(val isActive: Boolean, val isVerified: Boolean)
}
