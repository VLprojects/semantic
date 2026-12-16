package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.or
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Never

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
    fun `none of is the negation of any of`() {
        assertEquals(!Predicate.anyOf(isPositive, isEven), Predicate.noneOf(isPositive, isEven))
    }

    @Test
    fun `all of and any of keep the constants and the repeats as written`() {
        val isA = Predicate.named("isA", isPositive)

        assertEquals("unnamed predicate [isA and never and isA]", Predicate.allOf(isA, Never, isA).toString())
        assertEquals("unnamed predicate [isA or always]", Predicate.anyOf(isA, Always).toString())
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

    @Test
    fun `all of and any of of one predicate give the predicate itself`() {
        assertSame(isPositive, Predicate.allOf(isPositive))
        assertSame(isPositive, Predicate.anyOf(isPositive))
        assertSame(isPositive, Predicate.allOf(listOf(isPositive)))
        assertSame(isPositive, Predicate.anyOf(setOf(isPositive)))
    }

    @Test
    fun `all of and any of of no predicates give the constants`() {
        assertSame(Always, Predicate.allOf<Int>())
        assertSame(Never, Predicate.anyOf<Int>())
        assertTrue(Predicate.noneOf<Int>().evaluate(1))
    }

    @Test
    fun `none of one predicate is its negation`() {
        assertEquals(!isPositive, Predicate.noneOf(isPositive))
        assertFalse(Predicate.noneOf(isPositive).evaluate(1))
    }

    @Test
    fun `all of unfolds only a conjunction and any of only a disjunction`() {
        val isA = Predicate.named("isA", isPositive)
        val isB = Predicate.named("isB", isEven)
        val isC = Predicate.named("isC", isFailing)

        assertEquals("unnamed predicate [isA and isB and isC]", Predicate.allOf(isA and isB, isC).toString())
        assertEquals("unnamed predicate [isA or isB or isC]", Predicate.anyOf(isA, isB or isC).toString())
        assertEquals("unnamed predicate [(isA or isB) and isC]", Predicate.allOf(isA or isB, isC).toString())
        assertEquals("unnamed predicate [(isA and isB) or isC]", Predicate.anyOf(isA and isB, isC).toString())
    }

    @Test
    fun `a named predicate prints the name of a named predicate it holds`() {
        val isNegative = Predicate.named("isNegative", Predicate<Int> { number -> number < 0 })

        assertEquals("isDebt predicate [isNegative]", Predicate.named("isDebt", isNegative).toString())
        assertEquals("isRub predicate [is equal to RUB]", Predicate.named("isRub", Predicate.equalTo("RUB")).toString())
    }

    @Test
    fun `a predicate takes null when its type does`() {
        val isBlank = Predicate<String?> { value -> value.isNullOrBlank() }

        assertTrue(isBlank.evaluate(null))
        assertTrue(Predicate.allOf(isBlank, Predicate.nullValue()).evaluate(null))
        assertFalse(Predicate.anyOf(Predicate.notNullValue(), Predicate.equalTo<String?>("RUB")).evaluate(null))
    }

    @Test
    fun `a predicate of a wider type stands for a narrower one`() {
        val isPresent: Predicate<String> = Predicate.notNullValue()
        val isNumber: Predicate<Int> = Predicate.instanceOf<Number>()

        assertTrue(isPresent.evaluate("RUB"))
        assertTrue(isNumber.evaluate(1))
    }

    @Test
    fun `a lambda is a predicate`() {
        val isZero: Predicate<Int> = Predicate { number -> number == 0 }

        assertTrue(isZero.evaluate(0))
        assertFalse(isZero.evaluate(1))
    }
}
