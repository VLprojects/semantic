package pro.vlprojects.semantic.idiom.predicate.unit.binary.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their expressions`() {
        assertEquals("unnamed binary predicate [always]", Always.toString())
        assertEquals("unnamed binary predicate [never]", Never.toString())
    }
}
