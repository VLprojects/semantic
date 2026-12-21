package pro.vlprojects.semantic.design.add.relation.order

import pro.vlprojects.semantic.design.add.relation.ReflexiveRelation
import pro.vlprojects.semantic.design.add.relation.TransitiveRelation

/**
 * Preorder is a binary relation `≤` on a set `S` that is reflexive and transitive. The relation is
 * the test `a ≤ b` itself, so a lambda is a preorder.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - reflexivity: `a ≤ a`;
 * - transitivity: `a ≤ b ∧ b ≤ c ⇒ a ≤ c`.
 *
 * Consequences:
 * - `a ≤ b ∧ b ≤ a` is an equivalence: distinct elements may stand on one level, see [isEquivalent];
 * - `a < b`, that is `a ≤ b` without `b ≤ a`, is transitive and irreflexive;
 * - two elements may be incomparable, neither `a ≤ b` nor `b ≤ a`, see [isComparable].
 *
 * Examples: tasks by priority, where two tasks of one priority are equivalent and still differ;
 * prices that ignore the currency; reachability in a graph with cycles.
 *
 * ```kotlin
 * val byPriority = Preorder<Task> { left, right -> left.priority <= right.priority }
 *
 * byPriority.isLess(minor, critical) // true
 * byPriority.isEquivalent(first, second) // true for two tasks of one priority
 * ```
 */
public fun interface Preorder<A> : ReflexiveRelation<A>, TransitiveRelation<A> {

    /** One test: `a ≤ b`, the relation itself. */
    public fun isLessOrEqual(left: A, right: A): Boolean = invoke(left, right)

    /** One test: `a ≥ b`, that is `b ≤ a`. */
    public fun isGreaterOrEqual(left: A, right: A): Boolean = invoke(right, left)

    /** Up to two tests: `a < b`, that is `a ≤ b` without `b ≤ a`; the second runs only after the first holds. */
    public fun isLess(left: A, right: A): Boolean = invoke(left, right) && !invoke(right, left)

    /** Up to two tests: `a > b`, that is `b < a`. */
    public fun isGreater(left: A, right: A): Boolean = isLess(right, left)

    /** Up to two tests: `a ≤ b ∧ b ≤ a`, the two elements stand on one level. */
    public fun isEquivalent(left: A, right: A): Boolean = invoke(left, right) && invoke(right, left)

    /** Up to two tests: `a ≤ b ∨ b ≤ a`; the second runs only when the first fails. */
    public fun isComparable(left: A, right: A): Boolean = when {
        invoke(left, right) -> true
        else -> invoke(right, left)
    }
}
