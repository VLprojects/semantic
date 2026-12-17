package pro.vlprojects.semantic.design.add.structure.operation

public fun interface IdempotentOperation<A> : BinaryOperation<A> {
    // Valid by a·a = a: a repetition is the operand itself, O(1) with no operation
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand -> operand }
    }
}
