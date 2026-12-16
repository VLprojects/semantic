package pro.vlprojects.semantic.idiom.logic.unit

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.logic.Predicate
import pro.vlprojects.semantic.idiom.logic.allOf
import pro.vlprojects.semantic.idiom.logic.always
import pro.vlprojects.semantic.idiom.logic.and
import pro.vlprojects.semantic.idiom.logic.anyOf
import pro.vlprojects.semantic.idiom.logic.never
import pro.vlprojects.semantic.idiom.logic.noneOf
import pro.vlprojects.semantic.idiom.logic.not
import pro.vlprojects.semantic.idiom.logic.on
import pro.vlprojects.semantic.idiom.logic.or
import pro.vlprojects.semantic.idiom.logic.xor

class PredicateHelperTests {

    private val isPositive = Predicate<Int> { number -> number > 0 }

    private val isEven = Predicate<Int> { number -> number % 2 == 0 }

    private val isFailing = Predicate<Int> { error("The predicate must not be evaluated") }

    @Test
    fun `always holds and never does not`() {
        assertTrue(always.evaluate(null))
        assertFalse(never.evaluate("value"))
    }

    @Test
    fun `a constant fits a predicate of any type`() {
        assertTrue((isPositive and always).evaluate(1))
        assertFalse((isPositive and never).evaluate(1))
    }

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
    fun `all of holds when every predicate holds`() {
        assertTrue(allOf(isPositive, isEven).evaluate(2))
        assertFalse(allOf(isPositive, isEven).evaluate(1))
    }

    @Test
    fun `any of holds when some predicate holds`() {
        assertTrue(anyOf(isPositive, isEven).evaluate(-2))
        assertFalse(anyOf(isPositive, isEven).evaluate(-1))
    }

    @Test
    fun `none of holds when no predicate holds`() {
        assertTrue(noneOf(isPositive, isEven).evaluate(-1))
        assertFalse(noneOf(isPositive, isEven).evaluate(-2))
    }

    @Test
    fun `an empty collection gives the neutral value`() {
        assertTrue(allOf(emptyList<Predicate<Int>>()).evaluate(1))
        assertFalse(anyOf(emptyList<Predicate<Int>>()).evaluate(1))
        assertTrue(noneOf(emptyList<Predicate<Int>>()).evaluate(1))
    }

    @Test
    fun `a change of the collection after the call does not change the predicate`() {
        val predicates = mutableListOf(isPositive)
        val isAll = allOf(predicates)

        predicates.add(isEven)

        assertTrue(isAll.evaluate(1))
    }

    @Test
    fun `all of stops at the first predicate that does not hold`() {
        assertFalse(allOf(isPositive, isFailing).evaluate(-1))
    }

    @Test
    fun `any of stops at the first predicate that holds`() {
        assertTrue(anyOf(isPositive, isFailing).evaluate(1))
    }

    private class Account(val balance: Int)
}
