package pro.vlprojects.semantic.design.add.structure.operation

public fun interface IdempotentOperation<A> : BinaryOperation<A> {
    // Valid by a·a = a: a repetition is the value itself, O(1) with no operation
    override fun over(value: A): RepeatableOperation<A> = RepeatableOperation { times ->
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        value
    }
}
