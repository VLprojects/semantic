package pro.vlprojects.semantic.design.add.predicate.unit.binary.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their expressions`() {
        assertEquals("unnamed binary predicate [always]", Always.toString())
        assertEquals("unnamed binary predicate [never]", Never.toString())
    }
}
