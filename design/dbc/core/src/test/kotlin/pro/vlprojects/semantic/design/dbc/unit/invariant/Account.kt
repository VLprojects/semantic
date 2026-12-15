package pro.vlprojects.semantic.design.dbc.unit.invariant

import pro.vlprojects.semantic.design.dbc.invariant.Invariant
import pro.vlprojects.semantic.design.dbc.invariant.change

class Account(balance: Int) {

    var balance = balance
        private set

    fun withdraw(amount: Int) = change(INVARIANTS) { this.balance -= amount }

    companion object {

        private val INVARIANTS = listOf(
            Invariant.of<Account>({ this.balance >= 0 }) { "Balance is negative, [balance: ${this.balance}]" },
        )
    }
}
