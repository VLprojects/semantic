package pro.vlprojects.semantic.design.add.predicate.unit.unary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.describe
import pro.vlprojects.semantic.design.add.predicate.unary.describeOperand
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.on

class DescriptionHelperTests {

    private val isPositive = Predicate.named("isPositive", Predicate<Int> { number -> number > 0 })

    private val isEven = Predicate.named("isEven", Predicate<Int> { number -> number % 2 == 0 })

    @Test
    fun `a lambda is described as unnamed`() {
        assertEquals("unnamed", Predicate<Int> { number -> number > 0 }.describe())
    }

    @Test
    fun `a named predicate is described by its name`() {
        assertEquals("isPositive", isPositive.describe())
    }

    @Test
    fun `a predicate of the library is described by its expression`() {
        assertEquals("isPositive and isEven", (isPositive and isEven).describe())
    }

    @Test
    fun `a predicate of a class is described by its string`() {
        assertEquals("isPositive", IsPositive.describe())
    }

    @Test
    fun `an operand joined by a connective is described in parentheses`() {
        assertEquals("(isPositive and isEven)", (isPositive and isEven).describeOperand())
        assertEquals("balance isPositive", isPositive.on(Account::balance).describeOperand())
        assertEquals("not isPositive", (!isPositive).describeOperand())
        assertEquals("isPositive", isPositive.describeOperand())
    }

    private object IsPositive : Predicate<Int> {
        override fun evaluate(target: Int): Boolean = target > 0

        override fun toString(): String = "isPositive"
    }

    private class Account(val balance: Int)
}
