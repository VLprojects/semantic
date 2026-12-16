package pro.vlprojects.semantic.design.add.predicate.unit.binary.composite

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and
import pro.vlprojects.semantic.design.add.predicate.binary.composite.CompositePredicate
import pro.vlprojects.semantic.design.add.predicate.binary.iff
import pro.vlprojects.semantic.design.add.predicate.binary.implies
import pro.vlprojects.semantic.design.add.predicate.binary.not
import pro.vlprojects.semantic.design.add.predicate.binary.or
import pro.vlprojects.semantic.design.add.predicate.binary.provideDelegate
import pro.vlprojects.semantic.design.add.predicate.binary.xor

class CompositePredicateTests {

    private val hasEnoughMoney by Predicate<Int, Int> { balance, amount -> balance >= amount }

    private val isWithinLimit by Predicate<Int, Int> { _, amount -> amount <= 100 }

    private val isOpen by Predicate<Int, Int> { balance, _ -> balance > 0 }

    @Test
    fun `the connectives print their operands`() {
        assertEquals(
            "unnamed binary predicate [hasEnoughMoney and (isWithinLimit or isOpen)]",
            (hasEnoughMoney and (isWithinLimit or isOpen)).toString(),
        )
        assertEquals(
            "unnamed binary predicate [not (isOpen or isWithinLimit)]",
            Predicate.noneOf(isOpen, isWithinLimit).toString(),
        )
        assertEquals("unnamed binary predicate [hasEnoughMoney xor isOpen]", (hasEnoughMoney xor isOpen).toString())
        assertEquals(
            "unnamed binary predicate [isOpen implies hasEnoughMoney]",
            (isOpen implies hasEnoughMoney).toString(),
        )
        assertEquals("unnamed binary predicate [isOpen iff hasEnoughMoney]", (isOpen iff hasEnoughMoney).toString())
    }

    @Test
    fun `an operand without a name prints as unnamed`() {
        val isPositive = Predicate<Int, Int> { _, amount -> amount > 0 }

        assertEquals(
            "unnamed binary predicate [hasEnoughMoney and unnamed]",
            (hasEnoughMoney and isPositive).toString(),
        )
    }

    @Test
    fun `a named connective prints its name and its expression`() {
        val canPay = Predicate.named("canPay", hasEnoughMoney and isWithinLimit)

        assertEquals("canPay binary predicate [hasEnoughMoney and isWithinLimit]", canPay.toString())
    }

    @Test
    fun `connectives of the same operands differ in their hashes`() {
        val hashes = listOf(
            hasEnoughMoney and isOpen,
            hasEnoughMoney or isOpen,
            hasEnoughMoney xor isOpen,
            hasEnoughMoney iff isOpen,
            hasEnoughMoney implies isOpen,
        )
            .map { predicate -> predicate.hashCode() }

        assertEquals(hashes.size, hashes.toSet().size)
        assertNotEquals(hasEnoughMoney.hashCode(), (!hasEnoughMoney).hashCode())
    }

    @Test
    fun `connectives of the same operands are equal whatever their order but implies`() {
        assertEquals(hasEnoughMoney and isOpen, isOpen and hasEnoughMoney)
        assertEquals(hasEnoughMoney or isOpen, isOpen or hasEnoughMoney)
        assertEquals(hasEnoughMoney xor isOpen, isOpen xor hasEnoughMoney)
        assertEquals(hasEnoughMoney iff isOpen, isOpen iff hasEnoughMoney)
        assertNotEquals(hasEnoughMoney implies isOpen, isOpen implies hasEnoughMoney)
    }

    @Test
    fun `a chain of and equals all of its operands`() {
        assertEquals(
            Predicate.allOf(hasEnoughMoney, isWithinLimit, isOpen),
            hasEnoughMoney and (isWithinLimit and isOpen),
        )
    }

    @Test
    fun `every connective gives its operands`() {
        assertEquals(
            listOf(hasEnoughMoney, isOpen),
            ((hasEnoughMoney and isOpen) as CompositePredicate<Int, Int>).operands,
        )
        assertEquals(
            listOf(hasEnoughMoney, isOpen),
            ((hasEnoughMoney implies isOpen) as CompositePredicate<Int, Int>).operands,
        )
        assertEquals(listOf(hasEnoughMoney), ((!hasEnoughMoney) as CompositePredicate<Int, Int>).operands)
    }
}
