package pro.vlprojects.semantic.design.add.predicate.unit.unary.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.isAlways
import pro.vlprojects.semantic.design.add.predicate.unary.isNever
import pro.vlprojects.semantic.design.add.predicate.unary.on
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.unary.standard.Never
import kotlin.reflect.KClass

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

    @ParameterizedTest
    @MethodSource("evaluations")
    fun `a ready predicate answers for any target`(predicate: Predicate<Any?>, target: Any?, isExpected: Boolean) {
        assertEquals(isExpected, predicate.evaluate(target))
    }

    @ParameterizedTest
    @MethodSource("subtypes")
    fun `subtype of answers for any type`(predicate: Predicate<KClass<*>>, target: KClass<*>, isExpected: Boolean) {
        assertEquals(isExpected, predicate.evaluate(target))
    }

    @ParameterizedTest
    @MethodSource("equalPredicates")
    fun `equal ready predicates have equal hashes`(predicate: Predicate<*>, other: Predicate<*>) {
        assertEquals(predicate, other)
        assertEquals(other, predicate)
        assertEquals(predicate.hashCode(), other.hashCode())
    }

    @ParameterizedTest
    @MethodSource("unequalPredicates")
    fun `ready predicates of other values or of other kinds are not equal`(
        predicate: Predicate<*>,
        other: Predicate<*>,
    ) {
        assertNotEquals(predicate, other)
        assertNotEquals(other, predicate)
    }

    @Test
    fun `is in of no values, of one value or of repeats folds into the simplest predicate`() {
        assertSame(Never, Predicate.oneOf(emptyList<String>()))
        assertSame(Predicate.nullValue(), Predicate.oneOf<String?>(null, null))
        assertEquals(Predicate.equalTo("RUB"), Predicate.oneOf(setOf("RUB")))
        assertEquals(Predicate.oneOf("RUB", "USD"), Predicate.oneOf("RUB", "USD", "RUB"))
    }

    @Test
    fun `is in prints its values in the order given once each and null among them`() {
        assertEquals("unnamed predicate [is in (USD, RUB)]", Predicate.oneOf("USD", "RUB", "USD").toString())
        assertEquals("unnamed predicate [is in (RUB, null)]", Predicate.oneOf("RUB", null).toString())
    }

    @Test
    fun `a type without a name prints as unnamed`() {
        val anonymous = object {}

        assertEquals("unnamed predicate [is instance of unnamed]", Predicate.instanceOf(anonymous::class).toString())
        assertEquals("unnamed predicate [is subtype of unnamed]", Predicate.subtypeOf(anonymous::class).toString())
    }

    @Test
    fun `is equal to prints the value as it prints itself`() {
        assertEquals("unnamed predicate [is equal to Debt(amount=1)]", Predicate.equalTo(Debt(1)).toString())
    }

    @Test
    fun `the constants of the factory are told apart from any other predicate`() {
        assertTrue(Predicate.always<String>().isAlways())
        assertTrue(Predicate.never<String>().isNever())
        assertTrue(Predicate.oneOf<String>().isNever())
        assertFalse(Predicate.nullValue().isAlways())
        assertFalse(Predicate.named("isAny", Always).isAlways())
    }

    private class Account(val debt: Int?)

    private data class Debt(val amount: Int)

    companion object {

        @JvmStatic
        fun evaluations() = listOf(
            argumentSet("always holds for null", Always, null, true),
            argumentSet("never fails for a value", Never, 1, false),
            argumentSet("is null fails for an empty string", Predicate.nullValue(), "", false),
            argumentSet("is not null holds for an empty string", Predicate.notNullValue(), "", true),
            argumentSet("is equal to holds for an equal list", Predicate.equalTo(listOf(1, 2)), listOf(1, 2), true),
            argumentSet("is equal to fails for an equal value of another type", Predicate.equalTo(1), 1L, false),
            argumentSet("is equal to fails for null", Predicate.equalTo(1), null, false),
            argumentSet("is equal to holds for an equal data class", Predicate.equalTo(Debt(1)), Debt(1), true),
            argumentSet("is in fails for a value of another type", Predicate.oneOf(1, 2), 1L, false),
            argumentSet("is in fails for null without null", Predicate.oneOf(1, 2), null, false),
            argumentSet("is in holds for the last value", Predicate.oneOf(1, 2, 3), 3, true),
            argumentSet("is instance of a class holds for a primitive", Predicate.instanceOf<Int>(), 1, true),
            argumentSet("is instance of a class fails for a wider one", Predicate.instanceOf<Int>(), 1L, false),
            argumentSet(
                "is instance of an interface holds for its class",
                Predicate.instanceOf<CharSequence>(),
                "",
                true,
            ),
            argumentSet("is instance of any fails for null", Predicate.instanceOf<Any>(), null, false),
            argumentSet("is instance of any holds for a value", Predicate.instanceOf<Any>(), "", true),
        )

        @JvmStatic
        fun subtypes() = listOf(
            argumentSet("any is a supertype of a primitive", Predicate.subtypeOf<Any>(), Int::class, true),
            argumentSet("any is a supertype of an array", Predicate.subtypeOf<Any>(), IntArray::class, true),
            argumentSet(
                "a class is a subtype of its interface",
                Predicate.subtypeOf<CharSequence>(),
                String::class,
                true,
            ),
            argumentSet("a primitive is a subtype of itself", Predicate.subtypeOf<Int>(), Int::class, true),
            argumentSet("a primitive is not a subtype of another one", Predicate.subtypeOf<Int>(), Long::class, false),
            argumentSet(
                "an interface is not a subtype of its class",
                Predicate.subtypeOf<String>(),
                CharSequence::class,
                false,
            ),
        )

        @JvmStatic
        fun equalPredicates() = listOf(
            argumentSet("is null and is equal to null", Predicate.nullValue(), Predicate.equalTo(null)),
            argumentSet("is equal to of equal values", Predicate.equalTo(Debt(1)), Predicate.equalTo(Debt(1))),
            argumentSet("is in of a list and of values", Predicate.oneOf(listOf(1, 2)), Predicate.oneOf(2, 1)),
            argumentSet("is instance of one type", Predicate.instanceOf<Int>(), Predicate.instanceOf(Int::class)),
            argumentSet("is subtype of one type", Predicate.subtypeOf<Int>(), Predicate.subtypeOf(Int::class)),
        )

        @JvmStatic
        fun unequalPredicates() = listOf(
            argumentSet("always and never", Always, Never),
            argumentSet("is null and is not null", Predicate.nullValue(), Predicate.notNullValue()),
            argumentSet("is equal to of values of other types", Predicate.equalTo(1), Predicate.equalTo(1L)),
            argumentSet("is equal to and is in", Predicate.equalTo(1), Predicate.oneOf(1, 2)),
            argumentSet("is in of other values", Predicate.oneOf(1, 2), Predicate.oneOf(1, 3)),
            argumentSet("is instance of other types", Predicate.instanceOf<Number>(), Predicate.instanceOf<Int>()),
            argumentSet(
                "is instance of and is subtype of",
                Predicate.instanceOf<Number>(),
                Predicate.subtypeOf<Number>(),
            ),
        )
    }
}
