package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Semigroup
import pro.vlprojects.semantic.design.add.structure.group.combineAllOrNull

class SemigroupExtensionsTests {

    @Test
    fun `values are combined from left to right`() {
        assertEquals("abc", listOf("a", "b", "c").combineAllOrNull(concatenation))
    }

    @Test
    fun `one value is combined into itself`() {
        assertEquals("a", listOf("a").combineAllOrNull(concatenation))
    }

    @Test
    fun `no values are combined into null`() {
        assertNull(emptyList<String>().combineAllOrNull(concatenation))
    }

    private val concatenation = Semigroup.of<String> { left, right -> left + right }
}
