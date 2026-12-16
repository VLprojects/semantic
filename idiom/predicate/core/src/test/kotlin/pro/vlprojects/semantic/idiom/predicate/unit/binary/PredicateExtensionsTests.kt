package pro.vlprojects.semantic.idiom.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.and
import pro.vlprojects.semantic.idiom.predicate.binary.iff
import pro.vlprojects.semantic.idiom.predicate.binary.implies
import pro.vlprojects.semantic.idiom.predicate.binary.isAlways
import pro.vlprojects.semantic.idiom.predicate.binary.isNever
import pro.vlprojects.semantic.idiom.predicate.binary.not
import pro.vlprojects.semantic.idiom.predicate.binary.or
import pro.vlprojects.semantic.idiom.predicate.binary.provideDelegate
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never
import pro.vlprojects.semantic.idiom.predicate.binary.xor

class PredicateExtensionsTests {

    private val isGreater = Predicate<Int, Int> { first, second -> first > second }

    private val isEven = Predicate<Int, Int> { first, second -> (first + second) % 2 == 0 }

    private val isFailing = Predicate<Int, Int> { _, _ -> error("The predicate must not be evaluated") }

    @Test
    fun `the connectives answer as for one value`() {
        assertTrue((isGreater and isEven).evaluate(3, 1))
        assertFalse((isGreater and isEven).evaluate(2, 1))
        assertTrue((isGreater or isEven).evaluate(1, 1))
        assertTrue((isGreater xor isEven).evaluate(2, 1))
        assertFalse((isGreater implies isEven).evaluate(2, 1))
        assertTrue((isGreater iff isEven).evaluate(1, 2))
        assertTrue((!isGreater).evaluate(1, 2))
    }

    @Test
    fun `and, or and implies stop as soon as the answer is known`() {
        assertFalse((isGreater and isFailing).evaluate(1, 2))
        assertTrue((isGreater or isFailing).evaluate(2, 1))
        assertTrue((isGreater implies isFailing).evaluate(1, 2))
    }

    @Test
    fun `a predicate of wider types joins a narrower one`() {
        val isNotEqual = Predicate<Any?, Any?> { first, second -> first != second }

        assertTrue((isGreater and isNotEqual).evaluate(2, 1))
    }

    @Test
    fun `the connectives with a constant know the answer at once`() {
        assertSame(Never, isFailing and Never)
        assertSame(Always, isFailing or Always)
        assertSame(isGreater, isGreater xor Never)
        assertSame(Always, Never implies isFailing)
        assertSame(isGreater, Always iff isGreater)
        assertSame(Never, !Always)
    }

    @Test
    fun `the connectives of a predicate with itself know the answer at once`() {
        assertSame(isGreater, isGreater and isGreater)
        assertSame(isGreater, isGreater or isGreater)
        assertSame(Never, isGreater xor isGreater)
        assertSame(Always, isGreater implies isGreater)
        assertSame(Always, !isGreater iff !isGreater)
    }

    @Test
    fun `not swaps xor and iff and drops a double negation`() {
        assertEquals(isGreater iff isEven, !(isGreater xor isEven))
        assertEquals(isGreater xor isEven, !(isGreater iff isEven))
        assertSame(isGreater, !!isGreater)
    }

    @Test
    fun `is always and is never tell a constant from any other predicate`() {
        assertTrue(Always.isAlways())
        assertFalse(isGreater.isAlways())
        assertTrue(Never.isNever())
        assertFalse(isGreater.isNever())
    }

    @Test
    fun `a delegated predicate is named after its property`() {
        val isLess by Predicate<Int, Int> { first, second -> first < second }

        assertEquals("isLess binary predicate [lambda]", isLess.toString())
        assertTrue(isLess.evaluate(1, 2))
    }
}
