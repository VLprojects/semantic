package pro.vlprojects.semantic.idiom.predicate.unit.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.on
import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their expressions`() {
        assertEquals("predicate[unnamed][always]", Always.toString())
        assertEquals("predicate[unnamed][never]", Never.toString())
    }

    @Test
    fun `is null and is not null tell null from a value`() {
        assertTrue(Predicate.isNull().evaluate(null))
        assertFalse(Predicate.isNull().evaluate(1))
        assertTrue(Predicate.isNotNull().evaluate(1))
        assertFalse(Predicate.isNotNull().evaluate(null))
    }

    @Test
    fun `is null fits a predicate of any type`() {
        val hasNoDebt = Predicate.isNull().on(Account::debt)

        assertTrue(hasNoDebt.evaluate(Account(debt = null)))
        assertFalse(hasNoDebt.evaluate(Account(debt = 1)))
    }

    @Test
    fun `is equal to holds for an equal value`() {
        assertTrue(Predicate.isEqualTo("RUB").evaluate("RUB"))
        assertFalse(Predicate.isEqualTo("RUB").evaluate("USD"))
        assertFalse(Predicate.isEqualTo<String?>("RUB").evaluate(null))
    }

    @Test
    fun `is equal to null is is null`() {
        assertSame(Predicate.isNull(), Predicate.isEqualTo<String?>(null))
    }

    @Test
    fun `is in holds for a value among the values`() {
        val isMajor = Predicate.isIn("RUB", "USD", "EUR")

        assertTrue(isMajor.evaluate("USD"))
        assertFalse(isMajor.evaluate("CNY"))
    }

    @Test
    fun `is in holds for null among the values`() {
        assertTrue(Predicate.isIn("RUB", null).evaluate(null))
        assertFalse(Predicate.isIn<String?>("RUB", "USD").evaluate(null))
    }

    @Test
    fun `is in of no values is never and of one value is equal to`() {
        assertSame(Never, Predicate.isIn<String>())
        assertEquals(Predicate.isEqualTo("RUB"), Predicate.isIn("RUB", "RUB"))
    }

    @Test
    fun `a change of the values after the call does not change is in`() {
        val values = mutableListOf("RUB", "USD")
        val isMajor = Predicate.isIn(values)

        values.add("EUR")

        assertFalse(isMajor.evaluate("EUR"))
    }

    @Test
    fun `is instance of holds for an instance of the type and its subtypes`() {
        val isNumber = Predicate.isInstanceOf<Number>()

        assertTrue(isNumber.evaluate(1))
        assertTrue(isNumber.evaluate(1.5))
        assertFalse(isNumber.evaluate("1"))
        assertFalse(isNumber.evaluate(null))
    }

    @Test
    fun `the ready predicates print their expressions`() {
        assertEquals("predicate[unnamed][is null]", Predicate.isNull().toString())
        assertEquals("predicate[unnamed][is not null]", Predicate.isNotNull().toString())
        assertEquals("predicate[unnamed][is equal to RUB]", Predicate.isEqualTo("RUB").toString())
        assertEquals("predicate[unnamed][is in (RUB, USD)]", Predicate.isIn("RUB", "USD").toString())
        assertEquals("predicate[unnamed][is instance of Number]", Predicate.isInstanceOf<Number>().toString())
    }

    @Test
    fun `a ready predicate over a property reads as a sentence`() {
        assertEquals("predicate[unnamed][debt is null]", Predicate.isNull().on(Account::debt).toString())
    }

    @Test
    fun `the ready predicates are equal by their values`() {
        assertEquals(Predicate.isEqualTo("RUB"), Predicate.isEqualTo("RUB"))
        assertNotEquals(Predicate.isEqualTo("RUB"), Predicate.isEqualTo("USD"))
        assertEquals(Predicate.isIn("RUB", "USD"), Predicate.isIn("USD", "RUB"))
        assertEquals(Predicate.isInstanceOf<Number>(), Predicate.isInstanceOf(Number::class))
    }

    private class Account(val debt: Int?)
}
