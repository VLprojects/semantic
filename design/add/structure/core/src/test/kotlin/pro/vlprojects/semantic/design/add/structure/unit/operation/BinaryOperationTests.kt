package pro.vlprojects.semantic.design.add.structure.unit.operation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

class BinaryOperationTests {

    @Test
    fun `a binary operation is invoked as a function of two operands`() {
        val subtraction = BinaryOperation<Int> { left, right -> left - right }

        assertEquals(1, subtraction(3, 2))
    }
}
