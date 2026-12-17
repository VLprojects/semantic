package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Semigroup

class SemigroupTests {

    @Test
    fun `a semigroup is its associative operation`() {
        assertEquals(8, addition.over(5, 3))
        assertEquals(6, addition.over(1, 2, 3))
        assertEquals(20, addition.repeat(times = 3).over(5))
    }

    @Test
    fun `a semigroup over operands folds them`() {
        assertEquals(6, addition.over(listOf(1, 2, 3)))
        assertNull(addition.over(emptyList()))
    }

    private val addition = Semigroup<Int>(Int::plus)
}
