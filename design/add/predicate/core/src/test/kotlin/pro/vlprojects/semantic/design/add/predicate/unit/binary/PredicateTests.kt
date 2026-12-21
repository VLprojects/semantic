package pro.vlprojects.semantic.design.add.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never

class PredicateTests {

    private val hasEnoughMoney = Predicate<Int, Int> { balance, amount -> balance >= amount }

    private val isWithinLimit = Predicate<Int, Int> { _, amount -> amount <= 100 }

    private val isFailing = Predicate<Int, Int> { _, _ -> error("The predicate must not be evaluated") }

    @Test
    fun `all of holds when every predicate holds`() {
        assertTrue(Predicate.allOf(hasEnoughMoney, isWithinLimit).evaluate(500, 50))
        assertFalse(Predicate.allOf(hasEnoughMoney, isWithinLimit).evaluate(500, 200))
    }

    @Test
    fun `any of holds when some predicate holds`() {
        assertTrue(Predicate.anyOf(hasEnoughMoney, isWithinLimit).evaluate(10, 50))
        assertFalse(Predicate.anyOf(hasEnoughMoney, isWithinLimit).evaluate(10, 200))
    }

    @Test
    fun `none of holds when no predicate holds`() {
        assertTrue(Predicate.noneOf(hasEnoughMoney, isWithinLimit).evaluate(10, 200))
        assertFalse(Predicate.noneOf(hasEnoughMoney, isWithinLimit).evaluate(10, 50))
    }

    @Test
    fun `all of stops at the first predicate that does not hold`() {
        assertFalse(Predicate.allOf(hasEnoughMoney, isFailing).evaluate(10, 50))
    }

    @Test
    fun `always and never of the factory are the constants of the types asked`() {
        assertSame(Always, Predicate.always<Int, String>())
        assertSame(Never, Predicate.never<Int, String>())
    }

    @Test
    fun `a named predicate evaluates the predicate and prints the name`() {
        val canPay = Predicate.named("canPay", hasEnoughMoney)

        assertTrue(canPay.evaluate(500, 50))
        assertEquals("canPay binary predicate [lambda]", canPay.toString())
    }

    @Test
    fun `a predicate is invoked as a function`() {
        assertTrue(hasEnoughMoney(500, 50))
        assertFalse(hasEnoughMoney(10, 50))
    }

    @Test
    fun `any of stops at the first predicate that holds`() {
        assertTrue(Predicate.anyOf(hasEnoughMoney, isFailing).evaluate(500, 50))
    }

    @Test
    fun `all of and any of of one predicate give the predicate itself`() {
        assertSame(hasEnoughMoney, Predicate.allOf(hasEnoughMoney))
        assertSame(hasEnoughMoney, Predicate.anyOf(hasEnoughMoney))
        assertSame(hasEnoughMoney, Predicate.allOf(listOf(hasEnoughMoney)))
        assertSame(hasEnoughMoney, Predicate.anyOf(setOf(hasEnoughMoney)))
    }

    @Test
    fun `all of and any of of no predicates give the constants`() {
        assertSame(Always, Predicate.allOf<Int, Int>())
        assertSame(Never, Predicate.anyOf(emptyList<Predicate<Int, Int>>()))
        assertTrue(Predicate.noneOf<Int, Int>().evaluate(1, 2))
    }

    @Test
    fun `none of one predicate is its negation`() {
        assertEquals(!hasEnoughMoney, Predicate.noneOf(hasEnoughMoney))
        assertEquals(!Predicate.anyOf(hasEnoughMoney, isWithinLimit), Predicate.noneOf(hasEnoughMoney, isWithinLimit))
    }

    @Test
    fun `all of unfolds only a conjunction and any of only a disjunction`() {
        val hasMoney = Predicate.named("hasMoney", hasEnoughMoney)
        val isAllowed = Predicate.named("isAllowed", isWithinLimit)
        val isUnsafe = Predicate.named("isUnsafe", isFailing)

        assertEquals(
            "unnamed binary predicate [hasMoney and isAllowed and isUnsafe]",
            Predicate.allOf(hasMoney and isAllowed, isUnsafe).toString(),
        )
        assertEquals(
            "unnamed binary predicate [(hasMoney or isAllowed) and isUnsafe]",
            Predicate.allOf(hasMoney or isAllowed, isUnsafe).toString(),
        )
        assertEquals(
            "unnamed binary predicate [hasMoney or isAllowed or isUnsafe]",
            Predicate.anyOf(hasMoney, isAllowed or isUnsafe).toString(),
        )
    }

    @Test
    fun `a change of the collection after the call does not change the predicate`() {
        val predicates = mutableListOf(hasEnoughMoney)
        val isAll = Predicate.allOf(predicates)

        predicates.add(isWithinLimit)

        assertTrue(isAll.evaluate(500, 200))
    }

    @Test
    fun `a named predicate prints the name of a named predicate it holds`() {
        val canPay = Predicate.named("canPay", hasEnoughMoney)

        assertEquals("canBuy binary predicate [canPay]", Predicate.named("canBuy", canPay).toString())
    }

    @Test
    fun `a predicate takes null when its types do`() {
        val isSame = Predicate<String?, String?> { first, second -> first == second }

        assertTrue(isSame.evaluate(null, null))
        assertFalse(isSame.evaluate("RUB", null))
        assertTrue(Predicate.always<String?, String?>().evaluate(null, null))
        assertFalse(Predicate.never<String?, String?>().evaluate(null, null))
    }

    @Test
    fun `a predicate of wider types stands for narrower ones`() {
        val isAny: Predicate<String, Int> = Predicate<Any?, Any?> { first, _ -> first != null }

        assertTrue(isAny.evaluate("RUB", 1))
    }
}
