package pro.vlprojects.semantic.design.add.predicate.unit.binary

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.iff
import pro.vlprojects.semantic.design.add.predicate.binary.implies
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.simplify
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never
import pro.vlprojects.semantic.design.add.predicate.binary.xor

class SimplificationExtensionsTests {

    private val hasMoney = Predicate.named("hasMoney", Predicate<Int, Int> { balance, amount -> balance >= amount })

    private val isAllowed = Predicate.named("isAllowed", Predicate<Int, Int> { _, amount -> amount <= 100 })

    @Test
    fun `the connectives with a constant know the answer`() {
        assertSame(Never, (hasMoney and Never).simplify())
        assertSame(hasMoney, (hasMoney and Always).simplify())
        assertSame(Always, (hasMoney or Always).simplify())
        assertSame(hasMoney, (hasMoney xor Never).simplify())
        assertSame(Always, (Never implies hasMoney).simplify())
        assertSame(hasMoney, (Always iff hasMoney).simplify())
        assertSame(Never, (!Always).simplify())
    }

    @Test
    fun `not swaps xor and iff and drops a double negation`() {
        assertEquals(hasMoney iff isAllowed, (!(hasMoney xor isAllowed)).simplify())
        assertSame(hasMoney, (!!hasMoney).simplify())
    }

    @Test
    fun `a repeated operand counts once and the rest keep their order`() {
        assertSame(hasMoney, (hasMoney and hasMoney).simplify())
        assertEquals(
            "unnamed binary predicate [hasMoney or isAllowed]",
            Predicate.anyOf(hasMoney, isAllowed, hasMoney).simplify().toString(),
        )
    }

    @Test
    fun `a predicate with itself or its negation knows the answer`() {
        assertSame(Never, (hasMoney xor hasMoney).simplify())
        assertSame(Always, (hasMoney implies hasMoney).simplify())
        assertSame(Never, (hasMoney and !hasMoney).simplify())
        assertSame(Always, (hasMoney or !hasMoney).simplify())
    }

    @Test
    fun `an operand covered by another one is absorbed`() {
        assertSame(hasMoney, (hasMoney or (hasMoney and isAllowed)).simplify())
        assertSame(hasMoney, (hasMoney and (hasMoney or isAllowed)).simplify())
    }

    @Test
    fun `a named predicate keeps its name`() {
        val canPay = Predicate.named("canPay", hasMoney and hasMoney)

        assertEquals("canPay binary predicate [hasMoney]", canPay.simplify().toString())
    }

    @Test
    fun `a predicate with nothing to simplify is kept as it is`() {
        val rule = (hasMoney and !isAllowed) iff (hasMoney implies isAllowed)

        assertSame(rule, rule.simplify())
    }
}
