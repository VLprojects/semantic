package pro.vlprojects.semantic.design.add.predicate.unit.binary.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their expressions`() {
        assertEquals("unnamed binary predicate [always]", Always.toString())
        assertEquals("unnamed binary predicate [never]", Never.toString())
    }

    @Test
    fun `the constants answer the same for any values, null too`() {
        assertTrue(Always.evaluate(null, null))
        assertTrue(Always.evaluate(1, "RUB"))
        assertFalse(Never.evaluate(null, null))
        assertFalse(Never.evaluate(1, "RUB"))
    }
}
