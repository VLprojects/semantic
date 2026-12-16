package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.iff
import pro.vlprojects.semantic.design.add.predicate.unary.implies
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.on
import pro.vlprojects.semantic.design.add.predicate.unary.or
import pro.vlprojects.semantic.design.add.predicate.unary.simplify
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Never
import pro.vlprojects.semantic.design.add.predicate.unary.xor

class SimplificationExtensionsTests {

    @Test
    fun `and with never is never and with always is the other`() {
        assertSame(Never, (isA and Never).simplify())
        assertSame(isA, (Always and isA).simplify())
        assertSame(Always, Predicate.allOf(Always, Always).simplify())
    }

    @Test
    fun `or with always is always and with never is the other`() {
        assertSame(Always, (isA or Always).simplify())
        assertSame(isA, (Never or isA).simplify())
        assertSame(Never, Predicate.anyOf(Never, Never).simplify())
    }

    @Test
    fun `xor, implies and iff with a constant know the answer`() {
        assertSame(isA, (isA xor Never).simplify())
        assertEquals(!isA, (Always xor isA).simplify())
        assertSame(Always, (Never implies isA).simplify())
        assertSame(Always, (isA implies Always).simplify())
        assertSame(isA, (Always implies isA).simplify())
        assertEquals(!isA, (isA implies Never).simplify())
        assertSame(isA, (Always iff isA).simplify())
        assertEquals(!isA, (isA iff Never).simplify())
    }

    @Test
    fun `not swaps the constants, the null checks and xor with iff, and drops a double negation`() {
        assertSame(Never, (!Always).simplify())
        assertSame(Predicate.notNullValue(), (!Predicate.nullValue()).simplify())
        assertEquals(isA iff isB, (!(isA xor isB)).simplify())
        assertEquals(isA xor isB, (!(isA iff isB)).simplify())
        assertSame(isA, (!!isA).simplify())
    }

    @Test
    fun `a projection of a constant is the constant`() {
        val selectFailing = { _: Account -> error("The property must not be selected") }

        assertSame(Always, Always.on(selectFailing).simplify())
        assertSame(Never, (isA and Never).on(selectFailing).simplify())
    }

    @Test
    fun `a repeated operand counts once and the rest keep their order`() {
        assertSame(isA, (isA and isA).simplify())
        assertSame(isA, (isA or isA).simplify())
        assertEquals("unnamed predicate [isA and isB]", Predicate.allOf(isA, isB, isA).simplify().toString())
        assertEquals(Predicate.equalTo(1), (Predicate.equalTo(1) and Predicate.equalTo(1)).simplify())
    }

    @Test
    fun `a predicate with itself knows the answer`() {
        assertSame(Never, (isA xor isA).simplify())
        assertSame(Always, (isA implies isA).simplify())
        assertSame(Always, (!isA iff !isA).simplify())
    }

    @Test
    fun `a predicate with its negation knows the answer`() {
        assertSame(Never, (isA and isB and !isA).simplify())
        assertSame(Always, (isA or !isA).simplify())
        assertSame(Always, (isA xor !isA).simplify())
        assertSame(Never, (isA iff !isA).simplify())
        assertSame(Never, (Predicate.nullValue() and Predicate.notNullValue()).simplify())
    }

    @Test
    fun `an operand covered by another one is absorbed`() {
        assertSame(isA, (isA or (isA and isB)).simplify())
        assertSame(isA, (isA and (isA or isB)).simplify())
        assertEquals(isA and isC, (isA and (isA or isB) and isC).simplify())
    }

    @Test
    fun `equal to over values of an or folds into one of`() {
        val isMajor = Predicate.equalTo("RUB") or Predicate.equalTo("USD") or Predicate.oneOf("EUR", "RUB")

        assertEquals(Predicate.oneOf("RUB", "USD", "EUR"), isMajor.simplify())
        assertEquals(
            Predicate.oneOf<String?>("RUB", null),
            (Predicate.equalTo("RUB") or Predicate.nullValue()).simplify(),
        )
    }

    @Test
    fun `equal to over values of an and keeps the values in common`() {
        assertSame(Never, (Predicate.equalTo("RUB") and Predicate.equalTo("USD")).simplify())
        assertEquals(Predicate.equalTo("RUB"), (Predicate.equalTo("RUB") and Predicate.oneOf("RUB", "USD")).simplify())
        assertSame(Never, (Predicate.equalTo("EUR") and Predicate.oneOf("RUB", "USD")).simplify())
    }

    @Test
    fun `projections over one property fold into one`() {
        val isMajor = Predicate.equalTo("RUB").on(Account::currency) or Predicate.equalTo("USD").on(Account::currency)
        val isNone = Predicate.equalTo("RUB").on(Account::currency) and Predicate.equalTo("USD").on(Account::currency)

        assertEquals(Predicate.oneOf("RUB", "USD").on(Account::currency), isMajor.simplify())
        assertEquals("unnamed predicate [currency is in (RUB, USD)]", isMajor.simplify().toString())
        assertSame(Never, isNone.simplify())
    }

    @Test
    fun `a merged operand takes the place of the first one it merges`() {
        val isBlank = Predicate.named("isBlank", Predicate<String?> { value -> value!!.isBlank() })
        val isEmpty = (Predicate.nullValue() or isBlank or Predicate.equalTo<String?>("N/A")).simplify()
        val isMajor = Predicate.equalTo("RUB").on(Account::currency) or
            isA.on(Account::balance) or
            Predicate.equalTo("USD").on(Account::currency)

        assertEquals("unnamed predicate [is in (null, N/A) or isBlank]", isEmpty.toString())
        assertTrue(isEmpty.evaluate(null))
        assertEquals("unnamed predicate [currency is in (RUB, USD) or balance isA]", isMajor.simplify().toString())
    }

    @Test
    fun `the operands are simplified in place and the rest keeps its order`() {
        val rule = isC and (isA or Never) and (isB or (isB and isA))

        assertEquals("unnamed predicate [isC and isA and isB]", rule.simplify().toString())
    }

    @Test
    fun `a named predicate keeps its name`() {
        val canPay = Predicate.named("canPay", isA and isA)

        assertEquals("canPay predicate [isA]", canPay.simplify().toString())
    }

    @Test
    fun `a predicate with nothing to simplify is kept as it is`() {
        val isFirst = ((isA and isB) or !isC).on(Account::balance)
        val isSecond = (isA implies isC).on(Account::balance)
        val rule = isFirst xor isSecond

        assertSame(rule, rule.simplify())
    }

    @Test
    fun `a simplified predicate is kept by the next simplify`() {
        val rule = (isA and isA and isB).simplify()

        assertSame(rule, rule.simplify())
    }

    @ParameterizedTest
    @MethodSource("simplifications")
    fun `simplify gives the simplest equal predicate`(predicate: Predicate<Int>, expected: Predicate<Int>) {
        assertEquals(expected, predicate.simplify())
    }

    @ParameterizedTest
    @MethodSource("predicates")
    fun `a simplified predicate answers as the original one`(predicate: Predicate<Int>) {
        val simplified = predicate.simplify()

        for (number in -12..12) {
            assertEquals(predicate.evaluate(number), simplified.evaluate(number), "[number: $number]")
        }
    }

    @ParameterizedTest
    @MethodSource("predicates")
    fun `a simplified predicate is kept by the next simplify whatever it is`(predicate: Predicate<Int>) {
        val simplified = predicate.simplify()

        assertSame(simplified, simplified.simplify())
    }

    @Test
    fun `a named predicate keeps its name when what it holds becomes a constant`() {
        assertEquals(Predicate.named("isNone", Never), Predicate.named("isNone", isA and Never).simplify())
    }

    @Test
    fun `a projection simplifies its predicate`() {
        assertEquals(isA.on(Account::balance), (isA and isA).on(Account::balance).simplify())
    }

    @Test
    fun `projections over other properties are kept apart`() {
        val rule = Predicate.equalTo("RUB").on(Account::currency) and isA.on(Account::balance)

        assertSame(rule, rule.simplify())
    }

    @Test
    fun `projections over one property with complementary predicates fold into a constant`() {
        val isAny = Predicate.nullValue().on(Account::debt) or Predicate.notNullValue().on(Account::debt)
        val isNone = Predicate.nullValue().on(Account::debt) and Predicate.notNullValue().on(Account::debt)

        assertSame(Always, isAny.simplify())
        assertSame(Never, isNone.simplify())
    }

    private class Account(val currency: String, val balance: Int, val debt: Int? = null)

    companion object {

        private val isA = Predicate.named("isA", Predicate<Int> { number -> number > 0 })

        private val isB = Predicate.named("isB", Predicate<Int> { number -> number % 2 == 0 })

        private val isC = Predicate.named("isC", Predicate<Int> { number -> number > 10 })

        private val cases = listOf<Triple<String, Predicate<Int>, Predicate<Int>>>(
            Triple("not never is always", !Never, Always),
            Triple("never xor never is never", Never xor Never, Never),
            Triple("always xor always is never", Always xor Always, Never),
            Triple("always xor never is always", Always xor Never, Always),
            Triple("xor with always is the negation", isA xor Always, !isA),
            Triple("always iff always is always", Always iff Always, Always),
            Triple("never iff never is always", Never iff Never, Always),
            Triple("always iff never is never", Always iff Never, Never),
            Triple("iff with never is the negation", Never iff isA, !isA),
            Triple("iff with always is the other", isA iff Always, isA),
            Triple("always implies never is never", Always implies Never, Never),
            Triple("never implies never is always", Never implies Never, Always),
            Triple("is null xor is not null is always", Predicate.nullValue() xor Predicate.notNullValue(), Always),
            Triple("is null iff is not null is never", Predicate.nullValue() iff Predicate.notNullValue(), Never),
            Triple("is null or is not null is always", Predicate.nullValue() or Predicate.notNullValue(), Always),
            Triple("not is not null is is null", !Predicate.notNullValue(), Predicate.nullValue()),
            Triple("is null and is equal to is never", Predicate.nullValue() and Predicate.equalTo(1), Never),
            Triple(
                "is in and is in keep the values in common",
                Predicate.oneOf(1, 2, 3) and Predicate.oneOf(2, 3, 4),
                Predicate.oneOf(2, 3),
            ),
            Triple(
                "is in or is in keep all the values",
                Predicate.oneOf(1, 2) or Predicate.oneOf(2, 3),
                Predicate.oneOf(1, 2, 3),
            ),
            Triple(
                "is equal to and is in of other values is never",
                Predicate.equalTo(5) and Predicate.oneOf(1, 2),
                Never,
            ),
            Triple(
                "is in merged next to another operand",
                isA and Predicate.oneOf(1, 2, 3) and Predicate.oneOf(3, 4),
                isA and Predicate.equalTo(3),
            ),
            Triple("the operands of xor are simplified", (isA and isA) xor isB, isA xor isB),
            Triple("the operands of implies are simplified", (isA and Always) implies (isB or Never), isA implies isB),
            Triple("the operands of iff are simplified", (isA or isA) iff !!isB, isA iff isB),
            Triple("the operand of not is simplified", !(isA and isA), !isA),
            Triple("not of a simplified xor is iff", !((isA and Always) xor isB), isA iff isB),
            Triple("xor and iff of the same operands in and is never", (isA xor isB) and (isA iff isB), Never),
            Triple("xor and iff of the same operands in or is always", (isA xor isB) or (isA iff isB), Always),
            Triple("a negation absorbs an and that holds it", !isA or (!isA and isB), !isA),
            Triple(
                "a simplified and unfolds into its parent",
                isA and ((isB and isC) or Never),
                Predicate.allOf(isA, isB, isC),
            ),
            Triple("an or of constants that never hold empties an and", Predicate.anyOf(Never, Never) and isA, Never),
            Triple("an or without a common operand is not absorbed", isA and (isB or isC), isA and (isB or isC)),
            Triple("iff of equal ands is always", (isA and isB) iff (isB and isA), Always),
            Triple("xor of equal ors is never", (isA or isB) xor (isB or isA), Never),
            Triple("implies of a double negation is always", isA implies !!isA, Always),
        )

        @JvmStatic
        fun simplifications() = cases.map { (name, predicate, expected) -> argumentSet(name, predicate, expected) }

        @JvmStatic
        fun predicates() = cases.map { (name, predicate, _) -> argumentSet(name, predicate) }
    }
}
