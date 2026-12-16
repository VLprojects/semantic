package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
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

    private val isA = Predicate.named("isA", Predicate<Int> { number -> number > 0 })

    private val isB = Predicate.named("isB", Predicate<Int> { number -> number % 2 == 0 })

    private val isC = Predicate.named("isC", Predicate<Int> { number -> number > 10 })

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

    private class Account(val currency: String, val balance: Int)
}
