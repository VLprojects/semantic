package pro.vlprojects.semantic.design.add.predicate.unit.unary.composite

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.composite.CompositePredicate
import pro.vlprojects.semantic.design.add.predicate.unary.iff
import pro.vlprojects.semantic.design.add.predicate.unary.implies
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.or
import pro.vlprojects.semantic.design.add.predicate.unary.xor

class CompositePredicateTests {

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
        val isLambda = Predicate<Account> { account -> account.isActive }

        assertEquals("unnamed predicate [isActive and unnamed]", (isActive and isLambda).toString())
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

    @ParameterizedTest
    @MethodSource("equalPredicates")
    fun `equal connectives have equal hashes`(predicate: Predicate<*>, other: Predicate<*>) {
        assertEquals(predicate, other)
        assertEquals(other, predicate)
        assertEquals(predicate.hashCode(), other.hashCode())
    }

    @ParameterizedTest
    @MethodSource("unequalPredicates")
    fun `connectives of other operands or of other kinds are not equal`(predicate: Predicate<*>, other: Predicate<*>) {
        assertNotEquals(predicate, other)
        assertNotEquals(other, predicate)
    }

    @ParameterizedTest
    @MethodSource("descriptions")
    fun `a connective puts in parentheses only a connective it joins`(predicate: Predicate<*>, expected: String) {
        assertEquals(expected, predicate.toString())
    }

    @Test
    fun `a connective is not equal to a value of another class`() {
        assertFalse((isActive and isVerified).equals(null))
        assertFalse((isActive and isVerified).equals("isActive and isVerified"))
    }

    @Test
    fun `a connective evaluates its operands against the same target`() {
        val account = Account(isActive = true, isVerified = false)

        assertFalse((isActive and isVerified).evaluate(account))
        assertEquals(true, (isActive xor isVerified).evaluate(account))
    }

    private class Account(val isActive: Boolean, val isVerified: Boolean)

    companion object {

        private val isActive = Predicate.named("isActive", Predicate<Account> { account -> account.isActive })

        private val isVerified = Predicate.named("isVerified", Predicate<Account> { account -> account.isVerified })

        private val isOpen = Predicate.named("isOpen", Predicate<Account> { account -> account.isActive })

        @JvmStatic
        fun equalPredicates() = listOf(
            argumentSet(
                "and with the repeats in another order",
                isActive and isActive and isVerified,
                isActive and isVerified and isActive,
            ),
            argumentSet(
                "or of three in another order",
                isActive or isVerified or isOpen,
                isOpen or isActive or isVerified,
            ),
            argumentSet(
                "nested connectives in another order",
                (isActive and isVerified) or isOpen,
                isOpen or (isVerified and isActive),
            ),
            argumentSet("a negation of equal connectives", !(isActive xor isVerified), !(isVerified xor isActive)),
            argumentSet(
                "implies of equal operands",
                isActive implies (isVerified or isOpen),
                isActive implies (isOpen or isVerified),
            ),
        )

        @JvmStatic
        fun unequalPredicates() = listOf(
            argumentSet(
                "and with the repeats of other operands",
                isActive and isActive and isVerified,
                isActive and isVerified and isVerified,
            ),
            argumentSet(
                "and with a repeat and without it",
                isActive and isVerified and isActive,
                isActive and isVerified,
            ),
            argumentSet("a negation and its operand", !isActive, isActive),
            argumentSet("a double negation and its operand", !!isActive, isActive),
            argumentSet("xor and iff", isActive xor isVerified, isActive iff isVerified),
            argumentSet(
                "and and a named and",
                isActive and isVerified,
                Predicate.named("isBoth", isActive and isVerified),
            ),
        )

        @JvmStatic
        fun descriptions() = listOf(
            argumentSet(
                "a negation of a connective",
                !(isActive and isVerified),
                "unnamed predicate [not (isActive and isVerified)]",
            ),
            argumentSet("a double negation", !!isActive, "unnamed predicate [not not isActive]"),
            argumentSet(
                "a negation inside and",
                !isActive and isVerified,
                "unnamed predicate [not isActive and isVerified]",
            ),
            argumentSet(
                "xor inside iff",
                (isActive xor isVerified) iff isOpen,
                "unnamed predicate [(isActive xor isVerified) iff isOpen]",
            ),
            argumentSet(
                "implies on the right",
                isActive implies (isVerified implies isOpen),
                "unnamed predicate [isActive implies (isVerified implies isOpen)]",
            ),
            argumentSet(
                "a named connective inside and",
                Predicate.named("isBoth", isActive or isVerified) and isOpen,
                "unnamed predicate [isBoth and isOpen]",
            ),
            argumentSet(
                "a negation inside xor",
                (isActive and isVerified) xor !isOpen,
                "unnamed predicate [(isActive and isVerified) xor not isOpen]",
            ),
        )
    }
}
