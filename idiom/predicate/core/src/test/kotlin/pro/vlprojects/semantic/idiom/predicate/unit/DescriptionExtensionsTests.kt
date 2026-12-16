package pro.vlprojects.semantic.idiom.predicate.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

class DescriptionExtensionsTests {

    @Test
    fun `a lambda is described as a lambda`() {
        assertEquals("<lambda>", Predicate<Int> { number -> number > 0 }.describe())
    }

    @Test
    fun `a predicate of a class is described by its string`() {
        assertEquals("isPositive", IsPositive.describe())
    }

    @Test
    fun `a property reference is described by its name`() {
        assertEquals("balance", Account::balance.describe())
    }

    @Test
    fun `a function lambda is described as a lambda`() {
        assertEquals("<lambda>", { account: Account -> account.balance }.describe())
    }

    private object IsPositive : Predicate<Int> {
        override fun evaluate(target: Int): Boolean = target > 0

        override fun toString(): String = "isPositive"
    }

    private class Account(val balance: Int)
}
