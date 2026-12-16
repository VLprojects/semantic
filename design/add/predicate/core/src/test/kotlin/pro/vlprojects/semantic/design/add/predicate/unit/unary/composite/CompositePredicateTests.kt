package pro.vlprojects.semantic.design.add.predicate.unit.unary.composite

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.composite.CompositePredicate
import pro.vlprojects.semantic.design.add.predicate.unary.iff
import pro.vlprojects.semantic.design.add.predicate.unary.implies
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.or
import pro.vlprojects.semantic.design.add.predicate.unary.xor

class CompositePredicateTests {

    private val isActive = Predicate.named("isActive", Predicate<Account> { account -> account.isActive })

    private val isVerified = Predicate.named("isVerified", Predicate<Account> { account -> account.isVerified })

    @Test
    fun `a conjunction prints its operands joined with and`() {
        assertEquals("unnamed predicate [isActive and isVerified]", (isActive and isVerified).toString())
    }

    @Test
    fun `a disjunction prints its operands joined with or`() {
        assertEquals("unnamed predicate [isActive or isVerified]", (isActive or isVerified).toString())
    }

    @Test
    fun `an exclusive disjunction prints its operands joined with xor`() {
        assertEquals("unnamed predicate [isActive xor isVerified]", (isActive xor isVerified).toString())
    }

    @Test
    fun `an implication prints its operands joined with implies`() {
        assertEquals("unnamed predicate [isActive implies isVerified]", (isActive implies isVerified).toString())
    }

    @Test
    fun `an equivalence prints its operands joined with iff`() {
        assertEquals("unnamed predicate [isActive iff isVerified]", (isActive iff isVerified).toString())
    }

    @Test
    fun `a chain of implies groups from the left and prints it`() {
        val isOpen = Predicate.named("isOpen", Predicate<Account> { account -> account.isActive })

        assertEquals(
            "unnamed predicate [(isActive implies isVerified) implies isOpen]",
            (isActive implies isVerified implies isOpen).toString(),
        )
    }

    @Test
    fun `a negation prints not before its operand`() {
        assertEquals("unnamed predicate [not isActive]", (!isActive).toString())
        assertEquals(
            "unnamed predicate [not (isActive or isVerified)]",
            Predicate.noneOf(isActive, isVerified).toString(),
        )
    }

    @Test
    fun `an operand without a name prints as unnamed`() {
        val isOpen = Predicate<Account> { account -> account.isActive }

        assertEquals("unnamed predicate [isActive and unnamed]", (isActive and isOpen).toString())
    }

    @Test
    fun `connectives of the same operands differ in their hashes`() {
        val hashes = listOf(
            isActive and isVerified,
            isActive or isVerified,
            isActive xor isVerified,
            isActive iff isVerified,
            isActive implies isVerified,
        )
            .map { predicate -> predicate.hashCode() }

        assertEquals(hashes.size, hashes.toSet().size)
        assertNotEquals(isActive.hashCode(), (!isActive).hashCode())
    }

    @Test
    fun `connectives of the same operands are equal whatever their order`() {
        assertEquals(isActive and isVerified, isVerified and isActive)
        assertEquals(isActive or isVerified, isVerified or isActive)
        assertEquals(isActive xor isVerified, isVerified xor isActive)
        assertEquals(isActive iff isVerified, isVerified iff isActive)
        assertEquals(!isActive, !isActive)
    }

    @Test
    fun `an implication is equal only in the same order`() {
        assertEquals(isActive implies isVerified, isActive implies isVerified)
        assertNotEquals(isActive implies isVerified, isVerified implies isActive)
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
        assertEquals(
            listOf(isActive, isVerified),
            ((isActive implies isVerified) as CompositePredicate<Account>).operands,
        )
        assertEquals(listOf(isActive, isVerified), ((isActive iff isVerified) as CompositePredicate<Account>).operands)
        assertEquals(listOf(isActive), ((!isActive) as CompositePredicate<Account>).operands)
    }

    private class Account(val isActive: Boolean, val isVerified: Boolean)
}
