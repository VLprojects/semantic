package pro.vlprojects.semantic.design.add.structure.group

/**
 * CommutativeMonoid is an algebraic structure `(S, ·, e)` such that `(S, ·, e)` is a [Monoid] and
 * `(S, ·)` is a [CommutativeSemigroup].
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - commutativity: `a · b = b · a`;
 * - neutral element: `e · a = a · e = a`.
 *
 * Consequences:
 * - the order of operands does not matter, and a fold by a multiset takes `O(k log n)` operations, as
 *   in CommutativeSemigroup;
 * - a fold of no operands, an empty list or an empty multiset, gives `e` where CommutativeSemigroup
 *   rejects it, so a total of parts that may be missing needs no special case.
 *
 * Examples: addition with `0`, multiplication with `1`, union of sets with the empty set.
 *
 * ```kotlin
 * val total = CommutativeMonoid.of(operation = Long::plus, neutral = 0L)
 *
 * total.over(Multiset.of(199L to 3, 50L to 1_000_000)) // a cart by quantities
 * total.over(emptyList()) // 0, an empty cart
 * ```
 */
public interface CommutativeMonoid<A> : Monoid<A>, CommutativeSemigroup<A> {
    public companion object Factory {
        public fun <A> of(operation: CommutativeSemigroup<A>, neutral: A): CommutativeMonoid<A> =
            object : CommutativeMonoid<A> {
                override val neutral = neutral

                override fun invoke(left: A, right: A) = operation(left, right)
            }
    }
}
