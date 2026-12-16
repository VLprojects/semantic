package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.combineAll

class MonoidExtensionsTests {

    @Test
    fun `values are combined from left to right`() {
        assertEquals("abc", listOf("a", "b", "c").combineAll(concatenation))
    }

    @Test
    fun `values are combined with the neutral element first`() {
        assertEquals(6, listOf(1, 2, 3).combineAll(addition))
    }

    @Test
    fun `no values are combined into the neutral element`() {
        assertEquals(0, emptyList<Int>().combineAll(addition))
    }

    private val addition = Monoid.of(operation = Int::plus, neutral = 0)

    private val concatenation = Monoid.of<String>(operation = { left, right -> left + right }, neutral = "")
}
