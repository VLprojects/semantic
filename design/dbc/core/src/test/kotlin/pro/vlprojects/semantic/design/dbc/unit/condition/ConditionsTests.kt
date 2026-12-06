package pro.vlprojects.semantic.design.dbc.unit.condition

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.dbc.condition.PostconditionViolationException
import pro.vlprojects.semantic.design.dbc.condition.PreconditionViolationException
import pro.vlprojects.semantic.design.dbc.condition.postcondition
import pro.vlprojects.semantic.design.dbc.condition.precondition

class ConditionsTests {

    @Test
    fun `a precondition that holds passes`() {
        assertDoesNotThrow { precondition(true) { "Broken" } }
    }

    @Test
    fun `a broken precondition throws its message`() {
        val failure = assertThrows<PreconditionViolationException> { precondition(false) { "Cart is closed" } }

        assertEquals("Cart is closed", failure.message)
    }

    @Test
    fun `a precondition smart casts what it checked`() {
        val paidAt = listOf("2026-10-23").firstOrNull()

        precondition(paidAt != null) { "Order is not paid" }

        assertEquals(10, paidAt.length)
    }

    @Test
    fun `a precondition that holds does not build its message`() {
        var built = false

        precondition(true) { "Broken".also { built = true } }

        assertEquals(false, built)
    }

    @Test
    fun `a postcondition that holds passes`() {
        assertDoesNotThrow { postcondition(true) { "Broken" } }
    }

    @Test
    fun `a broken postcondition throws its message`() {
        val failure = assertThrows<PostconditionViolationException> { postcondition(false) { "Total is negative" } }

        assertEquals("Total is negative", failure.message)
    }
}
