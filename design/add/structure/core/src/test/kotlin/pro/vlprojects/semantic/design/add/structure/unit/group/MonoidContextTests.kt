package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.neutral

class MonoidContextTests {

    @Test
    fun `neutral gives the neutral element of the monoid in context`() {
        assertEquals(0, context(addition) { neutral() })
        assertEquals("", context(concatenation) { neutral() })
    }

    @Test
    fun `a function with the monoid as a context parameter starts from its neutral element`() {
        assertEquals(0, context(addition) { emptyTotal() })
        assertEquals(1, context(multiplication) { emptyTotal() })
    }

    context(monoid: Monoid<Int>)
    private fun emptyTotal() = neutral()

    private val addition = Monoid.of(operation = Int::plus, neutral = 0)

    private val multiplication = Monoid.of(operation = Int::times, neutral = 1)

    private val concatenation = Monoid.of(operation = String::plus, neutral = "")
}
