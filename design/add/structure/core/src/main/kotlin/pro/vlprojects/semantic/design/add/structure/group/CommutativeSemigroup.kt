package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.CommutativeOperation

/**
 * CommutativeSemigroup is an algebraic structure `(S, ·)` such that `(S, ·)` is a [Semigroup] and `·`
 * is commutative.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - commutativity: `a · b = b · a`.
 *
 * Consequences: the two laws together make the order of all operands free, so
 * - a fold of an unordered source, a `Set` or the values of a `Map`, gives one value however it is
 *   iterated;
 * - parts may be joined in any order, as they arrive, with no buffer to restore their order;
 * - equal operands may be gathered, `a · b · a · a · b = a³ · b²`, so a fold by multiplicities takes
 *   `O(k log n)` operations for `k` distinct operands.
 *
 * Examples: addition, multiplication, `max`, union of sets.
 *
 * ```kotlin
 * val total = CommutativeSemigroup<Long>(Long::plus)
 *
 * total.over(shardResults) // shards joined in the order they finish
 * total.over(mapOf(199L to 3, 50L to 1_000_000)) // a cart by quantities, about forty operations
 * ```
 */
public fun interface CommutativeSemigroup<A> : Semigroup<A>, CommutativeOperation<A> {

    /**
     * `O(k log m)` operations for `k` distinct operands of multiplicity up to `m`: each operand is
     * repeated by binary exponentiation and the results are folded, valid as commutativity lets equal
     * operands be gathered, `{a: 3, b: 2}` is `a · a · a · b · b`. A cart of a million items of one
     * price takes about forty operations.
     *
     * Takes operands already counted; a list with repeats is counted first, `groupingBy` and
     * `eachCount`, only when the operation costs more than hashing an operand. Every multiplicity is
     * positive, and at least one operand is required.
     */
    public fun over(multiplicities: Map<A, Int>): A = multiplicities
        .map { (operand, multiplicity) ->
            require(multiplicity >= 1) {
                "A multiplicity of an operand must be positive, [operand: $operand, multiplicity: $multiplicity]"
            }

            when (multiplicity) {
                1 -> operand
                else -> repeat(times = multiplicity - 1).over(operand)
            }
        }
        .let(::over)
}
