package pro.vlprojects.semantic.design.add.predicate.unit.binary.composite

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.composite.CompositePredicate
import pro.vlprojects.semantic.design.add.predicate.binary.iff
import pro.vlprojects.semantic.design.add.predicate.binary.implies
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.provideDelegate
import pro.vlprojects.semantic.design.add.predicate.binary.xor

class CompositePredicateTests {

    @Test
    fun `the connectives print their operands`() {
        assertEquals(
            "unnamed binary predicate [hasEnoughMoney and (isWithinLimit or isOpen)]",
            (hasEnoughMoney and (isWithinLimit or isOpen)).toString(),
        )
        assertEquals(
            "unnamed binary predicate [not (isOpen or isWithinLimit)]",
            Predicate.noneOf(isOpen, isWithinLimit).toString(),
        )
        assertEquals("unnamed binary predicate [hasEnoughMoney xor isOpen]", (hasEnoughMoney xor isOpen).toString())
        assertEquals(
            "unnamed binary predicate [isOpen implies hasEnoughMoney]",
            (isOpen implies hasEnoughMoney).toString(),
        )
        assertEquals("unnamed binary predicate [isOpen iff hasEnoughMoney]", (isOpen iff hasEnoughMoney).toString())
    }

    @Test
    fun `an operand without a name prints as unnamed`() {
        val isPositive = Predicate<Int, Int> { _, amount -> amount > 0 }

        assertEquals(
            "unnamed binary predicate [hasEnoughMoney and unnamed]",
            (hasEnoughMoney and isPositive).toString(),
        )
    }

    @Test
    fun `a named connective prints its name and its expression`() {
        val canPay = Predicate.named("canPay", hasEnoughMoney and isWithinLimit)

        assertEquals("canPay binary predicate [hasEnoughMoney and isWithinLimit]", canPay.toString())
    }

    @Test
    fun `connectives of the same operands differ in their hashes`() {
        val hashes = listOf(
            hasEnoughMoney and isOpen,
            hasEnoughMoney or isOpen,
            hasEnoughMoney xor isOpen,
            hasEnoughMoney iff isOpen,
            hasEnoughMoney implies isOpen,
        )
            .map { predicate -> predicate.hashCode() }

        assertEquals(hashes.size, hashes.toSet().size)
        assertNotEquals(hasEnoughMoney.hashCode(), (!hasEnoughMoney).hashCode())
    }

    @Test
    fun `connectives of the same operands are equal whatever their order but implies`() {
        assertEquals(hasEnoughMoney and isOpen, isOpen and hasEnoughMoney)
        assertEquals(hasEnoughMoney or isOpen, isOpen or hasEnoughMoney)
        assertEquals(hasEnoughMoney xor isOpen, isOpen xor hasEnoughMoney)
        assertEquals(hasEnoughMoney iff isOpen, isOpen iff hasEnoughMoney)
        assertNotEquals(hasEnoughMoney implies isOpen, isOpen implies hasEnoughMoney)
    }

    @Test
    fun `a chain of and equals all of its operands`() {
        assertEquals(
            Predicate.allOf(hasEnoughMoney, isWithinLimit, isOpen),
            hasEnoughMoney and (isWithinLimit and isOpen),
        )
    }

    @Test
    fun `every connective gives its operands`() {
        assertEquals(
            listOf(hasEnoughMoney, isOpen),
            ((hasEnoughMoney and isOpen) as CompositePredicate<Int, Int>).operands,
        )
        assertEquals(
            listOf(hasEnoughMoney, isOpen),
            ((hasEnoughMoney implies isOpen) as CompositePredicate<Int, Int>).operands,
        )
        assertEquals(listOf(hasEnoughMoney), ((!hasEnoughMoney) as CompositePredicate<Int, Int>).operands)
    }

    @ParameterizedTest
    @MethodSource("equalPredicates")
    fun `equal connectives have equal hashes`(predicate: Predicate<Int, Int>, other: Predicate<Int, Int>) {
        assertEquals(predicate, other)
        assertEquals(other, predicate)
        assertEquals(predicate.hashCode(), other.hashCode())
    }

    @ParameterizedTest
    @MethodSource("unequalPredicates")
    fun `connectives of other operands or of other kinds are not equal`(
        predicate: Predicate<Int, Int>,
        other: Predicate<Int, Int>,
    ) {
        assertNotEquals(predicate, other)
        assertNotEquals(other, predicate)
    }

    @ParameterizedTest
    @MethodSource("descriptions")
    fun `a connective puts in parentheses only a connective it joins`(
        predicate: Predicate<Int, Int>,
        expected: String,
    ) {
        assertEquals(expected, predicate.toString())
    }

    @Test
    fun `a connective is not equal to a value of another class`() {
        assertFalse((hasEnoughMoney and isOpen).equals(null))
        assertFalse((hasEnoughMoney and isOpen).equals("hasEnoughMoney and isOpen"))
    }

    companion object {

        private val hasEnoughMoney by Predicate<Int, Int> { balance, amount -> balance >= amount }

        private val isWithinLimit by Predicate<Int, Int> { _, amount -> amount <= 100 }

        private val isOpen by Predicate<Int, Int> { balance, _ -> balance > 0 }

        @JvmStatic
        fun equalPredicates() = listOf(
            argumentSet(
                "and with the repeats in another order",
                hasEnoughMoney and hasEnoughMoney and isOpen,
                hasEnoughMoney and isOpen and hasEnoughMoney,
            ),
            argumentSet(
                "nested connectives in another order",
                (hasEnoughMoney and isOpen) or isWithinLimit,
                isWithinLimit or (isOpen and hasEnoughMoney),
            ),
            argumentSet("a negation of equal connectives", !(hasEnoughMoney iff isOpen), !(isOpen iff hasEnoughMoney)),
            argumentSet(
                "implies of equal operands",
                hasEnoughMoney implies (isOpen or isWithinLimit),
                hasEnoughMoney implies (isWithinLimit or isOpen),
            ),
        )

        @JvmStatic
        fun unequalPredicates() = listOf(
            argumentSet(
                "and with the repeats of other operands",
                hasEnoughMoney and hasEnoughMoney and isOpen,
                hasEnoughMoney and isOpen and isOpen,
            ),
            argumentSet("a negation and its operand", !hasEnoughMoney, hasEnoughMoney),
            argumentSet("a double negation and its operand", !!hasEnoughMoney, hasEnoughMoney),
            argumentSet("xor and iff", hasEnoughMoney xor isOpen, hasEnoughMoney iff isOpen),
            argumentSet(
                "and and a named and",
                hasEnoughMoney and isOpen,
                Predicate.named("canPay", hasEnoughMoney and isOpen),
            ),
        )

        @JvmStatic
        fun descriptions() = listOf(
            argumentSet(
                "a negation of a connective",
                !(hasEnoughMoney and isOpen),
                "unnamed binary predicate [not (hasEnoughMoney and isOpen)]",
            ),
            argumentSet("a double negation", !!isOpen, "unnamed binary predicate [not not isOpen]"),
            argumentSet(
                "xor inside iff",
                (hasEnoughMoney xor isOpen) iff isWithinLimit,
                "unnamed binary predicate [(hasEnoughMoney xor isOpen) iff isWithinLimit]",
            ),
            argumentSet(
                "implies on the right",
                hasEnoughMoney implies (isOpen implies isWithinLimit),
                "unnamed binary predicate [hasEnoughMoney implies (isOpen implies isWithinLimit)]",
            ),
            argumentSet(
                "a named connective inside and",
                Predicate.named("canPay", hasEnoughMoney or isOpen) and isWithinLimit,
                "unnamed binary predicate [canPay and isWithinLimit]",
            ),
        )
    }
}
