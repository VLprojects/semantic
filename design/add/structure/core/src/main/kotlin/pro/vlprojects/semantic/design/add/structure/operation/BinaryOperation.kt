package pro.vlprojects.semantic.design.add.structure.operation

public fun interface BinaryOperation<A> : (A, A) -> A {
    public fun over(operand: A, vararg others: A): A = others.fold(operand, this)

    public fun over(operands: Iterable<A>): A? = operands.reduceOrNull(this)

    // Left-nested ((a·a)·a)·…, the only order defined without associativity: O(times) operations
    public fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            (1..times).fold(operand) { result, _ -> invoke(result, operand) }
        }
    }
}
