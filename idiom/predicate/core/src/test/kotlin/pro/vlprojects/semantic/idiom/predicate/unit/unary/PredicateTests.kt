package pro.vlprojects.semantic.idiom.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Never

class PredicateTests {

    private val isPositive = Predicate<Int> { number -> number > 0 }

    private val isEven = Predicate<Int> { number -> number % 2 == 0 }

    private val isFailing = Predicate<Int> { error("The predicate must not be evaluated") }

    @Test
    fun `all of holds when every predicate holds`() {
        assertTrue(Predicate.allOf(isPositive, isEven).evaluate(2))
        assertFalse(Predicate.allOf(isPositive, isEven).evaluate(1))
    }

    @Test
    fun `any of holds when some predicate holds`() {
        assertTrue(Predicate.anyOf(isPositive, isEven).evaluate(-2))
        assertFalse(Predicate.anyOf(isPositive, isEven).evaluate(-1))
    }

    @Test
    fun `none of holds when no predicate holds`() {
        assertTrue(Predicate.noneOf(isPositive, isEven).evaluate(-1))
        assertFalse(Predicate.noneOf(isPositive, isEven).evaluate(-2))
    }

    @Test
    fun `an empty collection gives the neutral value`() {
        assertTrue(Predicate.allOf(emptyList<Predicate<Int>>()).evaluate(1))
        assertFalse(Predicate.anyOf(emptyList<Predicate<Int>>()).evaluate(1))
        assertTrue(Predicate.noneOf(emptyList<Predicate<Int>>()).evaluate(1))
    }

    @Test
    fun `a change of the collection after the call does not change the predicate`() {
        val predicates = mutableListOf(isPositive)
        val isAll = Predicate.allOf(predicates)

        predicates.add(isEven)

        assertTrue(isAll.evaluate(1))
    }

    @Test
    fun `all of stops at the first predicate that does not hold`() {
        assertFalse(Predicate.allOf(isPositive, isFailing).evaluate(-1))
    }

    @Test
    fun `any of stops at the first predicate that holds`() {
        assertTrue(Predicate.anyOf(isPositive, isFailing).evaluate(1))
    }

    @Test
    fun `all of is never when one is never and skips always`() {
        assertSame(Never, Predicate.allOf(isFailing, Never))
        assertSame(isPositive, Predicate.allOf(Always, isPositive))
        assertSame(Always, Predicate.allOf(Always, Always))
    }

    @Test
    fun `any of is always when one is always and skips never`() {
        assertSame(Always, Predicate.anyOf(isFailing, Always))
        assertSame(isPositive, Predicate.anyOf(Never, isPositive))
        assertSame(Never, Predicate.anyOf(Never, Never))
    }

    @Test
    fun `all of and any of drop a repeated operand and keep the order`() {
        val isA = Predicate.named("isA", isPositive)
        val isB = Predicate.named("isB", isEven)

        assertSame(isA, Predicate.allOf(isA, isA))
        assertSame(isA, Predicate.anyOf(isA, isA))
        assertEquals("unnamed predicate [isA and isB]", Predicate.allOf(isA, isB, isA).toString())
        assertEquals("unnamed predicate [isA or isB]", Predicate.anyOf(isA, isB, isA).toString())
    }

    @Test
    fun `all of drops an operand equal to one built apart`() {
        assertEquals(Predicate.equalTo(1), Predicate.allOf(Predicate.equalTo(1), Predicate.equalTo(1)))
    }

    @Test
    fun `none of is the negation of any of`() {
        assertSame(Never, Predicate.noneOf(isFailing, Always))
        assertSame(Always, Predicate.noneOf<Int>())
    }

    @Test
    fun `always and never of the factory are the constants of the type asked`() {
        val isAny = Predicate.always<Int>()
        val isNone = Predicate.never<Int>()

        assertSame(Always, isAny)
        assertSame(Never, isNone)
    }

    @Test
    fun `a named predicate evaluates the predicate and prints the name`() {
        val isNegative = Predicate.named("isNegative", Predicate<Int> { number -> number < 0 })

        assertTrue(isNegative.evaluate(-1))
        assertFalse(isNegative.evaluate(1))
        assertEquals("isNegative predicate [lambda]", isNegative.toString())
    }
}
