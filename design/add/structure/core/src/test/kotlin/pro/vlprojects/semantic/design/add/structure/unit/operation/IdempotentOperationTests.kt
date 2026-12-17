package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation

class IdempotentOperationTests {

    @Test
    fun `an idempotent operation over one operand gives it without an operation`() {
        assertEquals(7, maximum.over(7))
        assertEquals(0, operations)
    }

    @Test
    fun `a repetition of an idempotent operation gives the operand without an operation`() {
        assertEquals(7, maximum.repeat(times = 1_000_000).over(7))
        assertEquals(0, operations)
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        assertThrows<IllegalArgumentException> { maximum.repeat(times = 0) }
    }

    private var operations = 0

    private val maximum = IdempotentOperation<Int> { left, right ->
        operations++
        maxOf(left, right)
    }
}
