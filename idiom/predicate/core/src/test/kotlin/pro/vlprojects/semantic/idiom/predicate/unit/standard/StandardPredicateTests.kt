package pro.vlprojects.semantic.idiom.predicate.unit.standard

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.Never

class StandardPredicateTests {

    @Test
    fun `the constants print their names`() {
        assertEquals("Always", Always.toString())
        assertEquals("Never", Never.toString())
    }
}
