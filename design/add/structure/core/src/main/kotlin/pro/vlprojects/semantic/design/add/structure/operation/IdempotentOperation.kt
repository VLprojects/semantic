package pro.vlprojects.semantic.design.add.structure.operation

/**
 * An idempotent operation is a binary operation `·` on a set `S` such that an operand joined with
 * itself gives itself.
 *
 * Laws, for all `a ∈ S`:
 * - idempotence: `a · a = a`.
 *
 * Consequences: `a · a · … · a = a` with any number of copies, so [repeat] gives the operand itself.
 *
 * Examples: `max`, `min`, union of sets, merge of maps where the right one overrides, the mean of two
 * numbers. Addition breaks the law: `1 + 1 ≠ 1`.
 *
 * ```kotlin
 * val union = IdempotentOperation<Set<String>> { left, right -> left + right }
 *
 * union.over(setOf("a"), setOf("a")) // [a]
 * ```
 */
public fun interface IdempotentOperation<A> : BinaryOperation<A> {

    /** `O(1)`, no operation for any [times]: the operand itself, valid by `a · a = a`. */
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand -> operand }
    }
}
