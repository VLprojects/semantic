package pro.vlprojects.semantic.design.add.law.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.group.LeftNeutralLaw
import pro.vlprojects.semantic.design.add.law.group.MonoidLaw
import pro.vlprojects.semantic.design.add.law.group.NeutralFoldLaw
import pro.vlprojects.semantic.design.add.structure.group.Monoid

class MonoidLawTests {

    @Test
    fun `a monoid law adds the neutral element to the laws of a semigroup`() {
        assertEquals(
            listOf("associativity", "fold", "repetition", "left neutral", "right neutral", "neutral fold"),
            MonoidLaw(Monoid.of(Int::plus, 0)).laws.map { law -> law.name },
        )
    }

    @Test
    fun `the addition of integers is a monoid`() {
        assertDoesNotThrow { MonoidLaw(Monoid.of(Int::plus, 0)).verify(samples = listOf(-5, 0, 1, 100)) }
    }

    @Test
    fun `an element that is neutral only on the right breaks the law`() {
        val failure = assertThrows<AssertionError> {
            LeftNeutralLaw(Monoid.of({ left: Int, _: Int -> left }, 0)).verify(samples = listOf(1))
        }

        assertEquals("Left neutrality is violated, [neutral: 0, a: 1, result: 0]", failure.message)
    }

    @Test
    fun `an element that is neutral only on the left breaks the law`() {
        val failure = assertThrows<AssertionError> {
            MonoidLaw(Monoid.of({ _: Int, right: Int -> right }, 0)).verify(samples = listOf(1))
        }

        assertEquals("Right neutrality is violated, [neutral: 0, a: 1, result: 0]", failure.message)
    }

    @Test
    fun `a monoid that folds no operands into another element breaks the law`() {
        val failure = assertThrows<AssertionError> { NeutralFoldLaw(foldFromOne).verify(samples = listOf(0, 1)) }

        assertEquals("Neutral fold is violated, [neutral: 0, result: 1]", failure.message)
    }

    private val foldFromOne = object : Monoid<Int> {
        override val neutral = 0

        override fun invoke(left: Int, right: Int) = left + right

        override fun over(operands: Iterable<Int>) = operands.fold(1, this)
    }
}
