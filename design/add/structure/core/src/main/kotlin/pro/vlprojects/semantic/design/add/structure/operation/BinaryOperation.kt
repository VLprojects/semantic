package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation on a set `S` is a map `· : S × S → S`. The set is given by the type `A`; a lambda
 * or a function reference is a binary operation.
 *
 * Laws: none. A law is a subtype of its own: [AssociativeOperation], [CommutativeOperation],
 * [IdempotentOperation].
 *
 * Consequences: without a law only one order of operands is defined, from left to right,
 * `((a · b) · c) · d`, and a law may perform the same methods faster.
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

    /** No operation: one operand is the value itself. */
    public fun over(operand: A): A = operand

    /** One operation: `left · right`, with no array of operands. */
    public fun over(left: A, right: A): A = invoke(left, right)

    /** `n - 1` operations for `n` operands, from left to right; at least one operand is required. */
    public fun over(vararg operands: A): A = operands.asList().let(::over)

    /**
     * `n - 1` operations for `n` operands, from left to right: the fewest possible when nothing is
     * known of the operands. One pass of one iterator, so an iterable that iterates once is folded
     * too. At least one operand is required.
     */
    public fun over(operands: Iterable<A>): A {
        val iterator = operands.iterator()
        require(iterator.hasNext()) { "An operation requires at least one operand" }

        return iterator.reduce(this)
    }

    /**
     * `O(times)` operations: makes `a ↦ a · a · … · a` with [times] operations, that is `times + 1`
     * copies of `a`, folded from left to right, the only order defined without a law. [times] counts
     * from one.
     */
    public fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            (1..times).fold(operand) { result, _ -> invoke(result, operand) }
        }
    }
}
