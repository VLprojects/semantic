package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation with the law of associativity, `(a · b) · c = a · (b · c)`: addition and
 * multiplication of integers, concatenation, `max`. `Double` breaks the law by rounding.
 *
 * Consequences:
 * - the grouping of operands does not matter, so a fold may be split into parts and the parts
 *   folded apart, in parallel or on other nodes, and joined in their order;
 * - `aᵐ · aⁿ = aᵐ⁺ⁿ`, so [repeat] takes `O(log n)` operations instead of `n`.
 */
public fun interface AssociativeOperation<A> : BinaryOperation<A> {

    /**
     * Repeats the operation by binary exponentiation: the operand doubled `2ᵏ` times is joined to the
     * result for each bit of [times]. `O(log times)` operations and `O(1)` memory.
     */
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            var result = operand
            var doubled = operand
            var remaining = times
            while (remaining > 0) {
                if (remaining % 2 == 1) result = invoke(result, doubled)
                doubled = invoke(doubled, doubled)
                remaining /= 2
            }
            result
        }
    }
}
