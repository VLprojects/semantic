package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation

class IdempotentOperationTests {

    @Test
    fun `a repetition of an idempotent operation is the value itself without an operation`() {
        var operations = 0
        val maximum = IdempotentOperation<Int> { left, right ->
            operations++
            maxOf(left, right)
        }

        assertEquals(7, maximum.over(7).repeat(times = 1_000_000))
        assertEquals(0, operations)
    }

    @Test
    fun `a repetition fewer than once is rejected`() {
        val maximum = IdempotentOperation<Int>(::maxOf)

        assertThrows<IllegalArgumentException> { maximum.over(7).repeat(times = 0) }
    }
}
