package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Semigroup

class SemigroupTests {

    @Test
    fun `a semigroup is its associative operation`() {
        val addition = Semigroup<Int>(Int::plus)

        assertEquals(8, addition.over(5, 3))
        assertEquals(20, addition.over(5).repeat(times = 3))
    }
}
