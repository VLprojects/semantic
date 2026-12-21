package pro.vlprojects.semantic.design.add.structure.group

/**
 * BoundedSemilattice is an algebraic structure `(S, ∨, 0)` such that `(S, ∨)` is a [Semilattice] and
 * `(S, ∨, 0)` is a [CommutativeMonoid].
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a ∨ b) ∨ c = a ∨ (b ∨ c)`;
 * - commutativity: `a ∨ b = b ∨ a`;
 * - idempotence: `a ∨ a = a`;
 * - neutral element: `0 ∨ a = a ∨ 0 = a`.
 *
 * Consequences:
 * - a fold depends only on the set of distinct operands, and no operands give `0`, so a state merged
 *   from any number of replicas, none included, has a value;
 * - `0` is the least element: `0 ∨ a = a` for every `a`, the state before any change.
 *
 * Examples: union of sets with the empty set, `max` of instants with `Instant.MIN`, `max` of
 * non-negative counters with `0`.
 *
 * ```kotlin
 * val seen = BoundedSemilattice.of<Set<String>>(operation = { left, right -> left + right }, neutral = emptySet())
 *
 * seen.over(replicas) // the events seen by any replica, an empty set when there are no replicas
 * ```
 */
public interface BoundedSemilattice<A> : Semilattice<A>, CommutativeMonoid<A> {
    public companion object Factory {
        public fun <A> of(operation: Semilattice<A>, neutral: A): BoundedSemilattice<A> =
            object : BoundedSemilattice<A> {
                override val neutral = neutral

                override fun invoke(left: A, right: A) = operation(left, right)
            }
    }
}
