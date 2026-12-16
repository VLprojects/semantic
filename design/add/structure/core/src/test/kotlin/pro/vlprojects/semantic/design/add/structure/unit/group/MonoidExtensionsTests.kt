package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.combineAll

class MonoidExtensionsTests {

    @Test
    fun `values are combined from left to right`() {
        assertEquals("abc", listOf("a", "b", "c").combineAll(Concatenation))
    }

    @Test
    fun `values are combined with the neutral element first`() {
        assertEquals(6, listOf(1, 2, 3).combineAll(Addition))
    }

    @Test
    fun `no values are combined into the neutral element`() {
        assertEquals(0, emptyList<Int>().combineAll(Addition))
    }

    private object Addition : Monoid<Int> {
        override val neutral = 0

        override fun combine(left: Int, right: Int) = left + right
    }

    private object Concatenation : Monoid<String> {
        override val neutral = ""

        override fun combine(left: String, right: String) = left + right
    }
}
