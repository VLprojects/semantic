package pro.vlprojects.semantic.design.add.structure.operation

public fun interface BinaryOperation<A> : (A, A) -> A {
    public fun over(left: A, right: A): A = invoke(left, right)

    // Left-nested ((a·a)·a)·…, the only order defined without associativity: O(times) operations
    public fun over(value: A): RepeatableOperation<A> = RepeatableOperation { times ->
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        (1..times).fold(value) { result, _ -> invoke(result, value) }
    }
}
