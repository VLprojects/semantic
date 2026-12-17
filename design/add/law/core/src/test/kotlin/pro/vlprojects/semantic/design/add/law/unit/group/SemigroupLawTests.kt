package pro.vlprojects.semantic.design.add.law.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.law.group.SemigroupLaw
import pro.vlprojects.semantic.design.add.structure.group.Semigroup

class SemigroupLawTests {

    @Test
    fun `a semigroup law gathers associativity, fold and repetition`() {
        assertEquals(
            listOf("associativity", "fold", "repetition"),
            SemigroupLaw(Semigroup(Int::plus)).laws.map { law -> law.name },
        )
    }

    @Test
    fun `the concatenation of strings is a semigroup`() {
        assertDoesNotThrow { SemigroupLaw(Semigroup(String::plus)).verify(samples = listOf("", "a", "bc")) }
    }

    @Test
    fun `the addition of doubles is not a semigroup`() {
        assertThrows<AssertionError> { SemigroupLaw(Semigroup(Double::plus)).verify(samples = listOf(0.1, 0.2, 0.3)) }
    }
}
