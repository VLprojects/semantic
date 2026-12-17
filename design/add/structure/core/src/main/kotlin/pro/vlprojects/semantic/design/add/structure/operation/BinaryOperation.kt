package pro.vlprojects.semantic.design.add.structure.operation

public fun interface BinaryOperation<A> : (A, A) -> A {

    public fun over(operand: A): A = operand

    public fun over(left: A, right: A): A = invoke(left, right)

    public fun over(vararg operands: A): A = operands.asList().let(::over)

    public fun over(operands: Iterable<A>): A {
        require(operands.any()) { "An operation requires at least one operand" }

        return operands.reduce(this)
    }

    // Left-nested ((a·a)·a)·…, the only order defined without associativity: O(times) operations
    public fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repetition of an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            (1..times).fold(operand) { result, _ -> invoke(result, operand) }
        }
    }
}
