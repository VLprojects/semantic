package pro.vlprojects.semantic.design.add.relation.order

/**
 * Total order is a binary relation `≤` on a set `S` that is a [PartialOrder] where any two elements
 * are comparable. TotalOrder is a [Comparator] itself: `a ≤ b` is `compare(a, b) <= 0`, so it sorts a
 * list and finds a maximum without a bridge.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - reflexivity: `a ≤ a`;
 * - antisymmetry: `a ≤ b ∧ b ≤ a ⇒ a = b`;
 * - transitivity: `a ≤ b ∧ b ≤ c ⇒ a ≤ c`;
 * - totality: `a ≤ b ∨ b ≤ a`.
 *
 * Consequences:
 * - one comparison answers every question of the order: `<`, `≤`, `=`, `>`, `≥`, where a partial
 *   order needs up to two tests;
 * - [partialCompare] never answers [PartialComparison.INCOMPARABLE], and [isComparable] holds always;
 * - [max] and [min] of two elements are one of them, so `max` and `min` are semilattices.
 *
 * A [Comparator] that breaks a law is not a total order: a `compareBy` over a part of a value breaks
 * antisymmetry, as two distinct values compare as equal; take a [Preorder] for it.
 *
 * Examples: numbers, instants, strings in lexicographic order.
 *
 * ```kotlin
 * val byDate = TotalOrder<LocalDate> { left, right -> left.compareTo(right) }
 * val natural = TotalOrder.of(naturalOrder<String>())
 *
 * dates.sortedWith(byDate)
 * byDate.max(signedAt, paidAt) // the later date
 * byDate.isBetween(paidAt, low = start, high = end) // start ≤ paidAt ≤ end
 * ```
 */
public fun interface TotalOrder<A> :
    PartialOrder<A>,
    Comparator<A> {

    /** One comparison: `compare(a, b) <= 0`. */
    override fun invoke(left: A, right: A): Boolean = compare(left, right) <= 0

    /** One comparison instead of two. */
    override fun isLess(left: A, right: A): Boolean = compare(left, right) < 0

    /** One comparison instead of two. */
    override fun isGreater(left: A, right: A): Boolean = compare(left, right) > 0

    /** One comparison instead of two: equal by antisymmetry. */
    override fun isEquivalent(left: A, right: A): Boolean = compare(left, right) == 0

    /** No comparison: any two elements are comparable by totality. */
    override fun isComparable(left: A, right: A): Boolean = true

    /** One comparison instead of two; never [PartialComparison.INCOMPARABLE]. */
    override fun partialCompare(left: A, right: A): PartialComparison {
        val comparison = compare(left, right)

        return when {
            comparison < 0 -> PartialComparison.LESS
            comparison > 0 -> PartialComparison.GREATER
            else -> PartialComparison.EQUAL
        }
    }

    /** One comparison: the greater element, [left] when the two are equal, as [maxOf]. */
    public fun max(left: A, right: A): A = when {
        compare(left, right) >= 0 -> left
        else -> right
    }

    /** One comparison: the lesser element, [left] when the two are equal, as [minOf]. */
    public fun min(left: A, right: A): A = when {
        compare(left, right) <= 0 -> left
        else -> right
    }

    /** Up to two comparisons: `low ≤ value ≤ high`, both bounds included; false when `low > high`. */
    public fun isBetween(value: A, low: A, high: A): Boolean = invoke(low, value) && invoke(value, high)

    public companion object Factory {
        /** Takes a [Comparator] that keeps the laws as a total order; no comparison is wrapped twice. */
        public fun <A> of(comparator: Comparator<A>): TotalOrder<A> = when (comparator) {
            is TotalOrder<A> -> comparator
            else -> TotalOrder(comparator::compare)
        }
    }
}
