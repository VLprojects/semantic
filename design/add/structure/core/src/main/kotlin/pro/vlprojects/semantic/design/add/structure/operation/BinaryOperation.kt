package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation `· : S × S → S` on a set `S`, given by the type `A`, with no law. A lambda or a
 * function reference is one.
 *
 * Without a law only one order of operands is defined, from left to right: `((a · b) · c) · d`.
 * A law of the operation is a subtype of its own, [AssociativeOperation], [CommutativeOperation],
 * [IdempotentOperation], and it may perform the same methods faster.
 *
 * Examples: subtraction, division, exponentiation; no law holds for them.
 *
 * ```kotlin
 * val subtraction = BinaryOperation<Int>(Int::minus)
 *
 * subtraction.over(10, 3, 2) // (10 - 3) - 2 = 5
 * subtraction.repeat(times = 2).over(5) // (5 - 5) - 5 = -5
 * ```
 */
public fun interface BinaryOperation<A> : (A, A) -> A {

    /** One operand needs no operation: gives [operand] itself. */
    public fun over(operand: A): A = operand

    /** Performs the operation once, `left · right`, with no array of operands. */
    public fun over(left: A, right: A): A = invoke(left, right)

    /** Performs the operation over [operands] from left to right; at least one operand is required. */
    public fun over(vararg operands: A): A = operands.asList().let(::over)

    /**
     * Performs the operation over [operands] from left to right, `n - 1` operations for `n` operands,
     * the fewest possible when nothing is known of the operands; at least one operand is required.
     */
    public fun over(operands: Iterable<A>): A {
        require(operands.any()) { "An operation requires at least one operand" }

        return operands.reduce(this)
    }

    /**
     * Makes the operation `a ↦ a · a · … · a` with [times] operations, that is `times + 1` copies of
     * `a`; [times] counts from one. Without a law it takes `times` operations from left to right.
     */
    public fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            (1..times).fold(operand) { result, _ -> invoke(result, operand) }
        }
    }
}
