package pro.vlprojects.semantic.idiom.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.and
import pro.vlprojects.semantic.idiom.predicate.unary.iff
import pro.vlprojects.semantic.idiom.predicate.unary.implies
import pro.vlprojects.semantic.idiom.predicate.unary.isAlways
import pro.vlprojects.semantic.idiom.predicate.unary.isNever
import pro.vlprojects.semantic.idiom.predicate.unary.not
import pro.vlprojects.semantic.idiom.predicate.unary.on
import pro.vlprojects.semantic.idiom.predicate.unary.or
import pro.vlprojects.semantic.idiom.predicate.unary.provideDelegate
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Never
import pro.vlprojects.semantic.idiom.predicate.unary.xor

class PredicateExtensionsTests {

    private val isPositive = Predicate<Int> { number -> number > 0 }

    private val isEven = Predicate<Int> { number -> number % 2 == 0 }

    private val isFailing = Predicate<Int> { error("The predicate must not be evaluated") }

    @Test
    fun `and holds when both hold`() {
        assertTrue((isPositive and isEven).evaluate(2))
        assertFalse((isPositive and isEven).evaluate(1))
        assertFalse((isPositive and isEven).evaluate(-2))
    }

    @Test
    fun `and does not evaluate the second when the first does not hold`() {
        assertFalse((isPositive and isFailing).evaluate(-1))
    }

    @Test
    fun `or holds when either holds`() {
        assertTrue((isPositive or isEven).evaluate(1))
        assertTrue((isPositive or isEven).evaluate(-2))
        assertFalse((isPositive or isEven).evaluate(-1))
    }

    @Test
    fun `or does not evaluate the second when the first holds`() {
        assertTrue((isPositive or isFailing).evaluate(1))
    }

    @Test
    fun `xor holds when exactly one holds`() {
        assertTrue((isPositive xor isEven).evaluate(1))
        assertTrue((isPositive xor isEven).evaluate(-2))
        assertFalse((isPositive xor isEven).evaluate(2))
        assertFalse((isPositive xor isEven).evaluate(-1))
    }

    @Test
    fun `not inverts the predicate`() {
        assertTrue((!isPositive).evaluate(-1))
        assertFalse(isPositive.not().evaluate(1))
    }

    @Test
    fun `a predicate of a wider type joins a narrower one`() {
        val isNotZero = Predicate<Number> { number -> number.toDouble() != 0.0 }

        assertTrue((isEven and isNotZero).evaluate(2))
        assertFalse((isEven and isNotZero).evaluate(0))
    }

    @Test
    fun `on evaluates the predicate over a property`() {
        val hasPositiveBalance = isPositive.on(Account::balance)

        assertTrue(hasPositiveBalance.evaluate(Account(balance = 10)))
        assertFalse(hasPositiveBalance.evaluate(Account(balance = 0)))
    }

    @Test
    fun `and with never is never and with always is the other`() {
        assertSame(Never, isFailing and Never)
        assertSame(Never, Never and isFailing)
        assertSame(isPositive, isPositive and Always)
        assertSame(isPositive, Always and isPositive)
    }

    @Test
    fun `or with always is always and with never is the other`() {
        assertSame(Always, isFailing or Always)
        assertSame(Always, Always or isFailing)
        assertSame(isPositive, isPositive or Never)
        assertSame(isPositive, Never or isPositive)
    }

    @Test
    fun `xor with never is the other and with always is its negation`() {
        assertSame(isPositive, isPositive xor Never)
        assertSame(isPositive, Never xor isPositive)
        assertTrue((isPositive xor Always).evaluate(-1))
        assertFalse((Always xor isPositive).evaluate(1))
        assertSame(Never, Always xor Always)
    }

    @Test
    fun `not swaps always and never`() {
        assertSame(Never, !Always)
        assertSame(Always, !Never)
    }

    @Test
    fun `on keeps a constant and does not select the property`() {
        val selectFailing = { _: Account -> error("The property must not be selected") }

        assertSame(Always, Always.on(selectFailing))
        assertSame(Never, Never.on(selectFailing))
    }

    @Test
    fun `is always and is never tell a constant from any other predicate`() {
        assertTrue(Always.isAlways())
        assertFalse(Never.isAlways())
        assertFalse(isPositive.isAlways())
        assertTrue(Never.isNever())
        assertFalse(Always.isNever())
        assertFalse(isPositive.isNever())
    }

    @Test
    fun `not swaps is null and is not null`() {
        assertSame(Predicate.notNullValue(), !Predicate.nullValue())
        assertSame(Predicate.nullValue(), !Predicate.notNullValue())
    }

    @Test
    fun `implies fails only when the first holds and the second does not`() {
        assertTrue((isPositive implies isEven).evaluate(2))
        assertFalse((isPositive implies isEven).evaluate(1))
        assertTrue((isPositive implies isEven).evaluate(-2))
        assertTrue((isPositive implies isEven).evaluate(-1))
    }

    @Test
    fun `implies does not evaluate the second when the first does not hold`() {
        assertTrue((isPositive implies isFailing).evaluate(-1))
    }

    @Test
    fun `iff holds when both hold or neither does`() {
        assertTrue((isPositive iff isEven).evaluate(2))
        assertTrue((isPositive iff isEven).evaluate(-1))
        assertFalse((isPositive iff isEven).evaluate(1))
        assertFalse((isPositive iff isEven).evaluate(-2))
    }

    @Test
    fun `implies with a constant knows the answer at once`() {
        assertSame(Always, Never implies isFailing)
        assertSame(Always, isFailing implies Always)
        assertSame(isPositive, Always implies isPositive)
        assertEquals(!isPositive, isPositive implies Never)
    }

    @Test
    fun `iff with a constant is the other or its negation`() {
        assertSame(isPositive, Always iff isPositive)
        assertSame(isPositive, isPositive iff Always)
        assertEquals(!isPositive, Never iff isPositive)
        assertEquals(!isPositive, isPositive iff Never)
    }

    @Test
    fun `not swaps xor and iff`() {
        assertEquals(isPositive iff isEven, !(isPositive xor isEven))
        assertEquals(isPositive xor isEven, !(isPositive iff isEven))
    }

    @Test
    fun `a double negation is the predicate itself`() {
        assertSame(isPositive, !!isPositive)
    }

    @Test
    fun `the connectives of a predicate with itself know the answer at once`() {
        assertSame(isPositive, isPositive and isPositive)
        assertSame(isPositive, isPositive or isPositive)
        assertSame(Never, isPositive xor isPositive)
        assertSame(Always, isPositive implies isPositive)
        assertSame(Always, isPositive iff isPositive)
    }

    @Test
    fun `equal predicates built apart join as one`() {
        assertSame(Never, Predicate.equalTo(1) xor Predicate.equalTo(1))
        assertSame(Always, !isPositive iff !isPositive)
    }

    @Test
    fun `a chain of and is one conjunction`() {
        val isA = Predicate.named("isA", isPositive)
        val isB = Predicate.named("isB", isEven)
        val isC = Predicate.named("isC", isFailing)

        assertEquals("unnamed predicate [isA and isB and isC]", (isA and isB and isC).toString())
        assertEquals("unnamed predicate [isA and isB and isC]", (isA and (isB and isC)).toString())
    }

    @Test
    fun `a chain of or is one disjunction`() {
        val isA = Predicate.named("isA", isPositive)
        val isB = Predicate.named("isB", isEven)
        val isC = Predicate.named("isC", isFailing)

        assertEquals("unnamed predicate [isA or isB or isC]", (isA or isB or isC).toString())
    }

    @Test
    fun `an and inside an or stays whole`() {
        val isA = Predicate.named("isA", isPositive)
        val isB = Predicate.named("isB", isEven)
        val isC = Predicate.named("isC", isFailing)

        assertEquals("unnamed predicate [isA and (isB or isC)]", (isA and (isB or isC)).toString())
    }

    @Test
    fun `a delegated predicate is named after its property`() {
        val isNegative by Predicate<Int> { number -> number < 0 }

        assertEquals("isNegative predicate [lambda]", isNegative.toString())
        assertTrue(isNegative.evaluate(-1))
    }

    private class Account(val balance: Int)
}
