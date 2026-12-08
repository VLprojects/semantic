package pro.vlprojects.semantic.design.dbc.unit.invariant

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.dbc.invariant.Invariant
import pro.vlprojects.semantic.design.dbc.invariant.InvariantViolationException
import pro.vlprojects.semantic.design.dbc.invariant.verify

class InvariantTests {

    private val positive = Invariant.of<Int>({ this > 0 }) { "Number is not positive, [number: $this]" }
    private val even = Invariant.of<Int>({ this % 2 == 0 }) { "Number is not even, [number: $this]" }

    @Test
    fun `an invariant that holds passes`() {
        assertDoesNotThrow { positive.verify(2) }
    }

    @Test
    fun `a broken invariant throws its message`() {
        val failure = assertThrows<InvariantViolationException> { positive.verify(-1) }

        assertEquals("Number is not positive, [number: -1]", failure.message)
    }

    @Test
    fun `a list of invariants throws on the first one broken`() {
        val failure = assertThrows<InvariantViolationException> { listOf(positive, even).verify(-1) }

        assertEquals("Number is not positive, [number: -1]", failure.message)
    }

    @Test
    fun `a list of invariants that all hold passes`() {
        assertDoesNotThrow { listOf(positive, even).verify(2) }
    }
}
