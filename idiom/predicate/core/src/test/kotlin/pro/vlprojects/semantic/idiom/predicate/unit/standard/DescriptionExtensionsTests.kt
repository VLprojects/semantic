package pro.vlprojects.semantic.idiom.predicate.unit.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.standard.toDescription

class DescriptionExtensionsTests {

    @Test
    fun `a lambda is described as a lambda`() {
        assertEquals("<lambda>", Predicate<Int> { number -> number > 0 }.toDescription())
    }

    @Test
    fun `a predicate of a class is described by its string`() {
        assertEquals("isPositive", IsPositive.toDescription())
    }

    @Test
    fun `a property reference is described by its name`() {
        assertEquals("balance", Account::balance.toDescription())
    }

    @Test
    fun `a function lambda is described as a lambda`() {
        assertEquals("<lambda>", { account: Account -> account.balance }.toDescription())
    }

    private object IsPositive : Predicate<Int> {
        override fun evaluate(target: Int): Boolean = target > 0

        override fun toString(): String = "isPositive"
    }

    private class Account(val balance: Int)
}
