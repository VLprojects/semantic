package pro.vlprojects.semantic.design.add.structure.operation

/**
 * An associative operation is a binary operation `·` on a set `S` such that the grouping of operands
 * does not change the value.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`.
 *
 * Consequences:
 * - a fold may be split into parts, the parts folded apart, in parallel or on other nodes, and joined
 *   in their order;
 * - powers add up, `aᵐ · aⁿ = aᵐ⁺ⁿ`, so [repeat] takes `O(log n)` operations instead of `n`.
 *
 * Examples: addition and multiplication of integers, concatenation of strings, `max`. Addition of
 * `Double` breaks the law by rounding: `(0.1 + 0.2) + 0.3 ≠ 0.1 + (0.2 + 0.3)`.
 *
 * ```kotlin
 * val concatenation = AssociativeOperation<String>(String::plus)
 *
 * concatenation.repeat(times = 39).over("─") // a line of 40 dashes in 9 operations
 * ```
 */
public fun interface AssociativeOperation<A> : BinaryOperation<A> {

    /**
     * `O(log times)` operations and `O(1)` memory, by binary exponentiation: the operand doubled `2ᵏ`
     * times is joined to the result for each set bit of [times], and no doubling is made past the
     * highest bit. Valid by associativity, as
     * `aᵐ · aⁿ = aᵐ⁺ⁿ` makes the grouping of copies free.
     */
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand ->
            var result = operand
            var doubled = operand
            var remaining = times
            while (remaining > 0) {
                if (remaining % 2 == 1) result = invoke(result, doubled)
                remaining /= 2
                if (remaining > 0) doubled = invoke(doubled, doubled)
            }
            result
        }
    }
}
