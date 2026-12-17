package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Monoid

class MonoidTests {

    @Test
    fun `a monoid built by the factory holds its operation and neutral element`() {
        assertEquals(8, addition.over(5, 3))
        assertEquals(0, addition.neutral)
    }

    @Test
    fun `a monoid over operands folds them from the neutral element`() {
        assertEquals(6, addition.over(listOf(1, 2, 3)))
        assertEquals(10, addition.over(1, 2, 3, 4))
    }

    @Test
    fun `a monoid over no operands gives the neutral element`() {
        assertEquals(0, addition.over(emptyList()))
        assertEquals(0, addition.over())
    }

    @Test
    fun `a monoid keeps the order of a non-commutative operation`() {
        assertEquals("abc", concatenation.over(listOf("a", "b", "c")))
        assertEquals("", concatenation.over())
    }

    @Test
    fun `a monoid repeats its operation as a semigroup does`() {
        assertEquals(20, addition.repeat(times = 3).over(5))
    }

    @Test
    fun `a monoid over operands takes one operation fewer than the operands`() {
        var operations = 0
        val counting = Monoid.of(
            operation = { left: Int, right: Int ->
                operations++
                left + right
            },
            neutral = 0,
        )

        assertEquals(6, counting.over(listOf(1, 2, 3)))
        assertEquals(2, operations)
    }

    private val addition = Monoid.of(operation = Int::plus, neutral = 0)

    private val concatenation = Monoid.of(operation = String::plus, neutral = "")
}
