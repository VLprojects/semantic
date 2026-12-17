package pro.vlprojects.semantic.design.add.relation.order

import pro.vlprojects.semantic.design.add.relation.AntisymmetricRelation

/**
 * Partial order is a binary relation `≤` on a set `S` that is reflexive, antisymmetric and
 * transitive: a [Preorder] where only equal elements stand on one level.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - reflexivity: `a ≤ a`;
 * - antisymmetry: `a ≤ b ∧ b ≤ a ⇒ a = b`;
 * - transitivity: `a ≤ b ∧ b ≤ c ⇒ a ≤ c`.
 *
 * Consequences:
 * - [isEquivalent] is the equality: `a ≤ b ∧ b ≤ a` exactly when `a = b`;
 * - two elements may still be incomparable, so a comparison has four answers, see [partialCompare];
 * - a finite set has minimal and maximal elements, and its elements may be sorted topologically.
 *
 * Examples: inclusion of sets, «divides» on positive integers, vector clocks, where two concurrent
 * writes are incomparable.
 *
 * ```kotlin
 * val inclusion = PartialOrder<Set<String>> { left, right -> right.containsAll(left) }
 *
 * inclusion.isLess(reader, editor) // true: an editor may do all a reader may
 * inclusion.partialCompare(reader, auditor) // INCOMPARABLE: each may do what the other may not
 * ```
 */
public fun interface PartialOrder<A> : Preorder<A>, AntisymmetricRelation<A> {

    /** Two tests, `a ≤ b` and `b ≤ a`, as the four answers need both; equal by antisymmetry when both hold. */
    public fun partialCompare(left: A, right: A): PartialComparison {
        val isBelow = invoke(left, right)
        val isAbove = invoke(right, left)

        return when {
            isBelow && isAbove -> PartialComparison.EQUAL
            isBelow -> PartialComparison.LESS
            isAbove -> PartialComparison.GREATER
            else -> PartialComparison.INCOMPARABLE
        }
    }
}
