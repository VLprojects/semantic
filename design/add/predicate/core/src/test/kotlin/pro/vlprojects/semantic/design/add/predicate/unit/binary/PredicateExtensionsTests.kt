package pro.vlprojects.semantic.design.add.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.iff
import pro.vlprojects.semantic.design.add.predicate.binary.implies
import pro.vlprojects.semantic.design.add.predicate.binary.isAlways
import pro.vlprojects.semantic.design.add.predicate.binary.isNever
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.provideDelegate
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never
import pro.vlprojects.semantic.design.add.predicate.binary.xor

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
        val first = Predicate<Unit, Unit> { _, _ -> isFirst }
        val second = Predicate<Unit, Unit> { _, _ -> isSecond }

        assertEquals(isAnd, (first and second).evaluate(Unit, Unit))
        assertEquals(isOr, (first or second).evaluate(Unit, Unit))
        assertEquals(isXor, (first xor second).evaluate(Unit, Unit))
        assertEquals(isImplied, (first implies second).evaluate(Unit, Unit))
        assertEquals(isIff, (first iff second).evaluate(Unit, Unit))
        assertEquals(isFirst.not(), (!first).evaluate(Unit, Unit))
    }

    @Test
    fun `the connectives pass both values to every operand`() {
        val isFirstGreater = Predicate<Int, Int> { first, second -> first > second }
        val isSecondGreater = Predicate<Int, Int> { first, second -> second > first }

        assertFalse((isFirstGreater and isSecondGreater).evaluate(2, 1))
        assertTrue((isFirstGreater xor isSecondGreater).evaluate(1, 2))
        assertFalse((isFirstGreater or isSecondGreater).evaluate(1, 1))
    }

    @Test
    fun `a delegated predicate is one instance on every read`() {
        val isLess by Predicate<Int, Int> { first, second -> first < second }

        assertSame(isLess, isLess)
    }

    @Test
    fun `a named constant is not a constant`() {
        assertFalse(Predicate.named("isAny", Always).isAlways())
        assertFalse(Predicate.named("isNone", Never).isNever())
    }
}
