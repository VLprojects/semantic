package pro.vlprojects.semantic.design.add.relation.unit.order

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.relation.order.PartialComparison
import pro.vlprojects.semantic.design.add.relation.order.PartialOrder

class PartialOrderTests {

    @Test
    fun `a subset is less than its superset`() {
        assertEquals(PartialComparison.LESS, inclusion.partialCompare(reader, editor))
    }

    @Test
    fun `a superset is greater than its subset`() {
        assertEquals(PartialComparison.GREATER, inclusion.partialCompare(editor, reader))
    }

    @Test
    fun `equal sets are equal`() {
        assertEquals(PartialComparison.EQUAL, inclusion.partialCompare(reader, setOf("read")))
    }

    @Test
    fun `sets that do not contain each other are incomparable`() {
        assertEquals(PartialComparison.INCOMPARABLE, inclusion.partialCompare(reader, auditor))
    }

    private val reader = setOf("read")

    private val editor = setOf("read", "write")

    private val auditor = setOf("audit")

    private val inclusion = PartialOrder<Set<String>> { left, right -> right.containsAll(left) }
}
