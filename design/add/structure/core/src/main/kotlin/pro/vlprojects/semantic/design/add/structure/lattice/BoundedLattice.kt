package pro.vlprojects.semantic.design.add.structure.lattice

import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement

/**
 * BoundedLattice is an algebraic structure `(L, ∨, ∧, 0, 1)` such that `(L, ∨, ∧)` is a [Lattice],
 * `(L, ∨, 0)` and `(L, ∧, 1)` are bounded semilattices. `0` is the bottom, `1` is the top.
 *
 * Laws, for all `a, b, c ∈ L`:
 * - the laws of a [Lattice];
 * - bounds: `0 ∨ a = a` and `1 ∧ a = a`.
 *
 * Consequences:
 * - `0 ≤ a ≤ 1` for every `a`;
 * - the bounds absorb: `1 ∨ a = 1` and `0 ∧ a = 0`, so [join] stops at the first `1` and [meet] at the
 *   first `0`;
 * - no operands have a value: the join of none is `0`, the meet of none is `1`.
 *
 * Examples: subsets of a finite set with the empty set and the whole set, `max` and `min` within
 * bounds, booleans.
 *
 * ```kotlin
 * val rights = BoundedLattice.of<Set<String>>(
 *     join = BoundedSemilattice.of(operation = { left, right -> left + right }, neutral = emptySet()),
 *     meet = BoundedSemilattice.of(operation = { left, right -> left intersect right }, neutral = everything),
 * )
 *
 * rights.meet.over(policies) // what every policy allows, everything when there are no policies
 * ```
 */
public interface BoundedLattice<A> : Lattice<A> {

    override val join: BoundedSemilattice<A>

    override val meet: BoundedSemilattice<A>

    public companion object Factory {

        /**
         * Its [join] and [meet] make use of the bounds, as `1 ∨ a = 1` and `0 ∧ a = 0`:
         * - `join.over(operands)` takes at most `n − 1` operations and none past the first top, at the
         *   cost of one `equals` per operand;
         * - `meet.over(operands)` takes the same and none past the first bottom;
         * - `over(multiset)` of either takes no operation when the multiset holds the bound, at the cost
         *   of one hash lookup, and `k − 1` operations for `k` distinct elements otherwise;
         * - `repeat(times)` of either takes no operation, as in a [Semilattice].
         */
        public fun <A> of(join: BoundedSemilattice<A>, meet: BoundedSemilattice<A>): BoundedLattice<A> =
            object : BoundedLattice<A> {
                override val join = join.withZeroElement(meet.neutral)

                override val meet = meet.withZeroElement(join.neutral)
            }
    }
}
