package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.iff
import pro.vlprojects.semantic.design.add.predicate.unary.implies
import pro.vlprojects.semantic.design.add.predicate.unary.isAlways
import pro.vlprojects.semantic.design.add.predicate.unary.isNever
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.on
import pro.vlprojects.semantic.design.add.predicate.unary.or
import pro.vlprojects.semantic.design.add.predicate.unary.provideDelegate
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Never
import pro.vlprojects.semantic.design.add.predicate.unary.xor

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
    fun `is always and is never tell a constant from any other predicate`() {
        assertTrue(Always.isAlways())
        assertFalse(Never.isAlways())
        assertFalse(isPositive.isAlways())
        assertTrue(Never.isNever())
        assertFalse(Always.isNever())
        assertFalse(isPositive.isNever())
    }

    @Test
    fun `the connectives keep the constants as written`() {
        val isA = Predicate.named("isA", isPositive)

        assertEquals("unnamed predicate [isA xor never]", (isA xor Never).toString())
        assertEquals("unnamed predicate [never implies isA]", (Never implies isA).toString())
        assertEquals("unnamed predicate [not not isA]", (!!isA).toString())
        assertEquals("unnamed predicate [balance always]", Always.on(Account::balance).toString())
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

    @ParameterizedTest
    @CsvSource(
        "true, true, true, true, false, true, true",
        "true, false, false, true, true, false, false",
        "false, true, false, true, true, true, false",
        "false, false, false, false, false, true, true",
    )
    fun `the connectives follow their truth tables`(
        isFirst: Boolean,
        isSecond: Boolean,
        isAnd: Boolean,
        isOr: Boolean,
        isXor: Boolean,
        isImplied: Boolean,
        isIff: Boolean,
    ) {
        val first = Predicate<Unit> { _ -> isFirst }
        val second = Predicate<Unit> { _ -> isSecond }

        assertEquals(isAnd, (first and second).evaluate(Unit))
        assertEquals(isOr, (first or second).evaluate(Unit))
        assertEquals(isXor, (first xor second).evaluate(Unit))
        assertEquals(isImplied, (first implies second).evaluate(Unit))
        assertEquals(isIff, (first iff second).evaluate(Unit))
        assertEquals(isFirst.not(), (!first).evaluate(Unit))
    }

    @Test
    fun `a null check guards the next operand of and and or`() {
        val isBlank = Predicate<String?> { value -> value!!.isBlank() }

        assertTrue((Predicate.nullValue() or isBlank).evaluate(null))
        assertFalse((Predicate.notNullValue() and isBlank).evaluate(null))
        assertTrue((Predicate.notNullValue() implies isBlank).evaluate(null))
    }

    @Test
    fun `on gives the selector the target as it is, null too`() {
        val hasNoLength = Predicate.nullValue().on { value: String? -> value?.length }

        assertTrue(hasNoLength.evaluate(null))
        assertFalse(hasNoLength.evaluate("RUB"))
    }

    @Test
    fun `on over a projection selects one property after the other`() {
        val isA = Predicate.named("isA", isPositive)
        val hasPositiveBalance = isA.on(Account::balance).on(Holder::account)

        assertTrue(hasPositiveBalance.evaluate(Holder(Account(balance = 1))))
        assertFalse(hasPositiveBalance.evaluate(Holder(Account(balance = 0))))
        assertEquals("unnamed predicate [account balance isA]", hasPositiveBalance.toString())
    }

    @Test
    fun `on over a method reference prints the name of the method`() {
        val isA = Predicate.named("isA", isPositive)

        assertEquals("unnamed predicate [doubled isA]", isA.on(Account::doubled).toString())
        assertTrue(isA.on(Account::doubled).evaluate(Account(balance = 1)))
    }

    @Test
    fun `a delegated predicate is one instance on every read`() {
        val isNegative by Predicate<Int> { number -> number < 0 }

        assertSame(isNegative, isNegative)
    }

    @Test
    fun `a named constant is not a constant`() {
        assertFalse(Predicate.named("isAny", Always).isAlways())
        assertFalse(Predicate.named("isNone", Never).isNever())
    }

    private class Holder(val account: Account)

    private class Account(val balance: Int) {
        fun doubled() = balance * 2
    }
}
