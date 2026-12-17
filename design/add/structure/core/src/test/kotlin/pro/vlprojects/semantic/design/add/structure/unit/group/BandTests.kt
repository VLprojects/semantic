package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.group.Band

class BandTests {

    @Test
    fun `a band performs its operation over operands in their order`() {
        assertEquals(3, first.over(3, 1, 2))
        assertEquals(2, first.over(listOf(2, 3, 1)))
    }

    @Test
    fun `a band repeats its operation as an idempotent operation without an operation`() {
        var operations = 0
        val counting = Band<Int> { left, _ ->
            operations++
            left
        }

        assertEquals(7, counting.repeat(times = 1_000_000).over(7))
        assertEquals(0, operations)
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        assertThrows<IllegalArgumentException> { first.repeat(times = 0) }
    }

    private val first = Band<Int> { left, _ -> left }
}
