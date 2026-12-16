package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

class UnaryOperationTests {

    @Test
    fun `a unary operation is invoked as a function of one operand`() {
        val negation = UnaryOperation<Int> { operand -> -operand }

        assertEquals(-3, negation(3))
    }
}
