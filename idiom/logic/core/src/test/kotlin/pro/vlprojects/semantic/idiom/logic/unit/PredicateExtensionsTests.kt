package pro.vlprojects.semantic.idiom.logic.unit

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.logic.Always
import pro.vlprojects.semantic.idiom.logic.Never
import pro.vlprojects.semantic.idiom.logic.Predicate
import pro.vlprojects.semantic.idiom.logic.and
import pro.vlprojects.semantic.idiom.logic.isAlways
import pro.vlprojects.semantic.idiom.logic.isNever
import pro.vlprojects.semantic.idiom.logic.not
import pro.vlprojects.semantic.idiom.logic.on
import pro.vlprojects.semantic.idiom.logic.or
import pro.vlprojects.semantic.idiom.logic.xor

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

    private class Account(val balance: Int)
}
