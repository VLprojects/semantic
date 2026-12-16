package pro.vlprojects.semantic.design.dbc.unit.invariant

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.design.dbc.invariant.InvariantViolationException

class ChangeTests {

    @Test
    fun `a change that keeps the invariants applies the mutation and returns the target`() {
        val account = Account(balance = 10)

        val changed = account.withdraw(amount = 4)

        assertSame(account, changed)
        assertEquals(6, account.balance)
    }

    @Test
    fun `a change that breaks an invariant throws after the mutation`() {
        val account = Account(balance = 10)

        val failure = assertThrows<InvariantViolationException> { account.withdraw(amount = 15) }

        assertEquals("Balance is negative, [balance: -5]", failure.message)
        assertEquals(-5, account.balance)
    }
}
