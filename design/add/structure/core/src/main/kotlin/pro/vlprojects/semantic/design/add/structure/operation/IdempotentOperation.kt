package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation with the law of idempotence, `a · a = a`.
 *
 * Examples: `max`, `min`, union of sets, merge of maps where the right one overrides, the mean of two
 * numbers. Addition breaks the law: `1 + 1 ≠ 1`.
 *
 * ```kotlin
 * val union = IdempotentOperation<Set<String>> { left, right -> left + right }
 *
 * union.over(setOf("a"), setOf("a")) // [a]
 * ```
 *
 * Consequence: `a · a · … · a = a` with any number of copies, so [repeat] gives the operand itself.
 */
public fun interface IdempotentOperation<A> : BinaryOperation<A> {

    /** Gives the operand itself with no operation, `O(1)` for any [times]. */
    override fun repeat(times: Int): UnaryOperation<A> {
        require(times >= 1) { "Repeating an operation requires a positive count, [times: $times]" }

        return UnaryOperation { operand -> operand }
    }
}
