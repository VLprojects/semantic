package pro.vlprojects.semantic.design.add.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.iff
import pro.vlprojects.semantic.design.add.predicate.binary.implies
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.simplify
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never
import pro.vlprojects.semantic.design.add.predicate.binary.xor

class SimplificationExtensionsTests {

    @Test
    fun `the connectives with a constant know the answer`() {
        assertSame(Never, (hasMoney and Never).simplify())
        assertSame(hasMoney, (hasMoney and Always).simplify())
        assertSame(Always, (hasMoney or Always).simplify())
        assertSame(hasMoney, (hasMoney xor Never).simplify())
        assertSame(Always, (Never implies hasMoney).simplify())
        assertSame(hasMoney, (Always iff hasMoney).simplify())
        assertSame(Never, (!Always).simplify())
    }

    @Test
    fun `not swaps xor and iff and drops a double negation`() {
        assertEquals(hasMoney iff isAllowed, (!(hasMoney xor isAllowed)).simplify())
        assertSame(hasMoney, (!!hasMoney).simplify())
    }

    @Test
    fun `a repeated operand counts once and the rest keep their order`() {
        assertSame(hasMoney, (hasMoney and hasMoney).simplify())
        assertEquals(
            "unnamed binary predicate [hasMoney or isAllowed]",
            Predicate.anyOf(hasMoney, isAllowed, hasMoney).simplify().toString(),
        )
    }

    @Test
    fun `a predicate with itself or its negation knows the answer`() {
        assertSame(Never, (hasMoney xor hasMoney).simplify())
        assertSame(Always, (hasMoney implies hasMoney).simplify())
        assertSame(Never, (hasMoney and !hasMoney).simplify())
        assertSame(Always, (hasMoney or !hasMoney).simplify())
    }

    @Test
    fun `an operand covered by another one is absorbed`() {
        assertSame(hasMoney, (hasMoney or (hasMoney and isAllowed)).simplify())
        assertSame(hasMoney, (hasMoney and (hasMoney or isAllowed)).simplify())
    }

    @Test
    fun `a named predicate keeps its name`() {
        val canPay = Predicate.named("canPay", hasMoney and hasMoney)

        assertEquals("canPay binary predicate [hasMoney]", canPay.simplify().toString())
    }

    @Test
    fun `a predicate with nothing to simplify is kept as it is`() {
        val rule = (hasMoney and !isAllowed) iff (hasMoney implies isAllowed)

        assertSame(rule, rule.simplify())
    }

    @ParameterizedTest
    @MethodSource("simplifications")
    fun `simplify gives the simplest equal predicate`(predicate: Predicate<Int, Int>, expected: Predicate<Int, Int>) {
        assertEquals(expected, predicate.simplify())
    }

    @ParameterizedTest
    @MethodSource("predicates")
    fun `a simplified predicate answers as the original one`(predicate: Predicate<Int, Int>) {
        val simplified = predicate.simplify()

        for (balance in 0..150 step 50) {
            for (amount in 0..150 step 50) {
                assertEquals(
                    predicate.evaluate(balance, amount),
                    simplified.evaluate(balance, amount),
                    "[balance: $balance, amount: $amount]",
                )
            }
        }
    }

    @ParameterizedTest
    @MethodSource("predicates")
    fun `a simplified predicate is kept by the next simplify whatever it is`(predicate: Predicate<Int, Int>) {
        val simplified = predicate.simplify()

        assertSame(simplified, simplified.simplify())
    }

    @Test
    fun `a named predicate keeps its name when what it holds becomes a constant`() {
        assertEquals(Predicate.named("canPay", Never), Predicate.named("canPay", hasMoney and Never).simplify())
    }

    companion object {

        private val hasMoney = Predicate.named("hasMoney", Predicate<Int, Int> { balance, amount -> balance >= amount })

        private val isAllowed = Predicate.named("isAllowed", Predicate<Int, Int> { _, amount -> amount <= 100 })

        private val isOpen = Predicate.named("isOpen", Predicate<Int, Int> { balance, _ -> balance > 0 })

        private val cases = listOf<Triple<String, Predicate<Int, Int>, Predicate<Int, Int>>>(
            Triple("not never is always", !Never, Always),
            Triple("or with never is the other", Never or hasMoney, hasMoney),
            Triple("and of always is always", Predicate.allOf(Always, Always), Always),
            Triple("or of never is never", Predicate.anyOf(Never, Never), Never),
            Triple("always xor always is never", Always xor Always, Never),
            Triple("always xor never is always", Always xor Never, Always),
            Triple("xor with always is the negation", hasMoney xor Always, !hasMoney),
            Triple("always iff never is never", Always iff Never, Never),
            Triple("never iff never is always", Never iff Never, Always),
            Triple("iff with never is the negation", hasMoney iff Never, !hasMoney),
            Triple("implies always is always", hasMoney implies Always, Always),
            Triple("always implies is the other", Always implies hasMoney, hasMoney),
            Triple("implies never is the negation", hasMoney implies Never, !hasMoney),
            Triple("always implies never is never", Always implies Never, Never),
            Triple("not iff is xor", !(hasMoney iff isAllowed), hasMoney xor isAllowed),
            Triple("iff of a predicate and its negation is never", hasMoney iff !hasMoney, Never),
            Triple("xor of a predicate and its negation is always", hasMoney xor !hasMoney, Always),
            Triple("iff of a predicate with itself is always", !hasMoney iff !hasMoney, Always),
            Triple("the operands of xor are simplified", (hasMoney and hasMoney) xor isAllowed, hasMoney xor isAllowed),
            Triple(
                "the operands of implies are simplified",
                (hasMoney and Always) implies (isAllowed or Never),
                hasMoney implies isAllowed,
            ),
            Triple("the operand of not is simplified", !(hasMoney or hasMoney), !hasMoney),
            Triple(
                "xor and iff of the same operands in and is never",
                (hasMoney xor isOpen) and (hasMoney iff isOpen),
                Never,
            ),
            Triple(
                "xor and iff of the same operands in or is always",
                (hasMoney xor isOpen) or (hasMoney iff isOpen),
                Always,
            ),
            Triple("a negation absorbs an and that holds it", !hasMoney or (!hasMoney and isOpen), !hasMoney),
            Triple(
                "a simplified and unfolds into its parent",
                hasMoney and ((isAllowed and isOpen) or Never),
                Predicate.allOf(hasMoney, isAllowed, isOpen),
            ),
            Triple(
                "an or without a common operand is not absorbed",
                hasMoney and (isAllowed or isOpen),
                hasMoney and (isAllowed or isOpen),
            ),
            Triple("a repeated operand of or counts once", hasMoney or isOpen or hasMoney, hasMoney or isOpen),
            Triple("xor of equal ors is never", (hasMoney or isOpen) xor (isOpen or hasMoney), Never),
        )

        @JvmStatic
        fun simplifications() = cases.map { (name, predicate, expected) -> argumentSet(name, predicate, expected) }

        @JvmStatic
        fun predicates() = cases.map { (name, predicate, _) -> argumentSet(name, predicate) }
    }
}
