package pro.vlprojects.semantic.idiom.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never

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
    fun `all of and any of with the constants know the answer at once`() {
        assertSame(Never, Predicate.allOf(isFailing, Never))
        assertSame(hasEnoughMoney, Predicate.allOf(Always, hasEnoughMoney))
        assertSame(Always, Predicate.anyOf(isFailing, Always))
        assertSame(hasEnoughMoney, Predicate.anyOf(Never, hasEnoughMoney))
        assertSame(Always, Predicate.noneOf<Int, Int>())
    }

    @Test
    fun `all of and any of drop a repeated operand and keep the order`() {
        val hasMoney = Predicate.named("hasMoney", hasEnoughMoney)
        val isAllowed = Predicate.named("isAllowed", isWithinLimit)

        assertSame(hasMoney, Predicate.allOf(hasMoney, hasMoney))
        assertEquals(
            "unnamed binary predicate [hasMoney or isAllowed]",
            Predicate.anyOf(hasMoney, isAllowed, hasMoney).toString(),
        )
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
}
