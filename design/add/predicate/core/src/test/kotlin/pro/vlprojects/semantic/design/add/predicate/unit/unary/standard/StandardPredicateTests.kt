package pro.vlprojects.semantic.design.add.predicate.unit.unary.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.on
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their expressions`() {
        assertEquals("unnamed predicate [always]", Always.toString())
        assertEquals("unnamed predicate [never]", Never.toString())
    }

    @Test
    fun `is null and is not null tell null from a value`() {
        assertTrue(Predicate.nullValue().evaluate(null))
        assertFalse(Predicate.nullValue().evaluate(1))
        assertTrue(Predicate.notNullValue().evaluate(1))
        assertFalse(Predicate.notNullValue().evaluate(null))
    }

    @Test
    fun `is null fits a predicate of any type`() {
        val hasNoDebt = Predicate.nullValue().on(Account::debt)

        assertTrue(hasNoDebt.evaluate(Account(debt = null)))
        assertFalse(hasNoDebt.evaluate(Account(debt = 1)))
    }

    @Test
    fun `is equal to holds for an equal value`() {
        assertTrue(Predicate.equalTo("RUB").evaluate("RUB"))
        assertFalse(Predicate.equalTo("RUB").evaluate("USD"))
        assertFalse(Predicate.equalTo<String?>("RUB").evaluate(null))
    }

    @Test
    fun `is equal to null is is null`() {
        assertSame(Predicate.nullValue(), Predicate.equalTo<String?>(null))
    }

    @Test
    fun `is in holds for a value among the values`() {
        val isMajor = Predicate.oneOf("RUB", "USD", "EUR")

        assertTrue(isMajor.evaluate("USD"))
        assertFalse(isMajor.evaluate("CNY"))
    }

    @Test
    fun `is in holds for null among the values`() {
        assertTrue(Predicate.oneOf("RUB", null).evaluate(null))
        assertFalse(Predicate.oneOf<String?>("RUB", "USD").evaluate(null))
    }

    @Test
    fun `is in of no values is never and of one value is equal to`() {
        assertSame(Never, Predicate.oneOf<String>())
        assertEquals(Predicate.equalTo("RUB"), Predicate.oneOf("RUB", "RUB"))
    }

    @Test
    fun `a change of the values after the call does not change is in`() {
        val values = mutableListOf("RUB", "USD")
        val isMajor = Predicate.oneOf(values)

        values.add("EUR")

        assertFalse(isMajor.evaluate("EUR"))
    }

    @Test
    fun `is instance of holds for an instance of the type and its subtypes`() {
        val isNumber = Predicate.instanceOf<Number>()

        assertTrue(isNumber.evaluate(1))
        assertTrue(isNumber.evaluate(1.5))
        assertFalse(isNumber.evaluate("1"))
        assertFalse(isNumber.evaluate(null))
    }

    @Test
    fun `subtype of holds for the type itself and its subtypes`() {
        val isNumberType = Predicate.subtypeOf<Number>()

        assertTrue(isNumberType.evaluate(Number::class))
        assertTrue(isNumberType.evaluate(Int::class))
        assertFalse(isNumberType.evaluate(String::class))
        assertFalse(isNumberType.evaluate(Any::class))
    }

    @Test
    fun `the ready predicates print their expressions`() {
        assertEquals("unnamed predicate [is null]", Predicate.nullValue().toString())
        assertEquals("unnamed predicate [is not null]", Predicate.notNullValue().toString())
        assertEquals("unnamed predicate [is equal to RUB]", Predicate.equalTo("RUB").toString())
        assertEquals("unnamed predicate [is in (RUB, USD)]", Predicate.oneOf("RUB", "USD").toString())
        assertEquals("unnamed predicate [is instance of Number]", Predicate.instanceOf<Number>().toString())
        assertEquals("unnamed predicate [is subtype of Number]", Predicate.subtypeOf<Number>().toString())
    }

    @Test
    fun `a ready predicate over a property reads as a sentence`() {
        assertEquals("unnamed predicate [debt is null]", Predicate.nullValue().on(Account::debt).toString())
    }

    @Test
    fun `the ready predicates are equal by their values`() {
        assertEquals(Predicate.equalTo("RUB"), Predicate.equalTo("RUB"))
        assertNotEquals(Predicate.equalTo("RUB"), Predicate.equalTo("USD"))
        assertEquals(Predicate.oneOf("RUB", "USD"), Predicate.oneOf("USD", "RUB"))
        assertEquals(Predicate.instanceOf<Number>(), Predicate.instanceOf(Number::class))
        assertEquals(Predicate.subtypeOf<Number>(), Predicate.subtypeOf(Number::class))
    }

    private class Account(val debt: Int?)
}
