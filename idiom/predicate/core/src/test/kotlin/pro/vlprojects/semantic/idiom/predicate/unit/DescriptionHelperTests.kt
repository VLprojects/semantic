package pro.vlprojects.semantic.idiom.predicate.unit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.describe

class DescriptionHelperTests {

    @Test
    fun `a property reference is described by its name`() {
        assertEquals("balance", Account::balance.describe())
    }

    @Test
    fun `a function lambda is described as unnamed`() {
        assertEquals("unnamed", { account: Account -> account.balance }.describe())
    }

    private class Account(val balance: Int)
}
