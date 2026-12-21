package pro.vlprojects.semantic.design.add.structure.lattice

import pro.vlprojects.semantic.design.add.structure.group.Semilattice

/**
 * DistributiveLattice is an algebraic structure `(L, ∨, ∧)` such that `(L, ∨, ∧)` is a [Lattice] and
 * each operation distributes over the other.
 *
 * Laws, for all `a, b, c ∈ L`:
 * - the laws of a [Lattice];
 * - distributivity: `a ∧ (b ∨ c) = (a ∧ b) ∨ (a ∧ c)`, and so `a ∨ (b ∧ c) = (a ∨ b) ∧ (a ∨ c)`: each
 *   law follows from the other.
 *
 * Consequences:
 * - every expression of `∨` and `∧` has a normal form, a join of meets or a meet of joins, as a
 *   condition is brought to a disjunctive normal form;
 * - cancellation: `a ∧ x = a ∧ y` and `a ∨ x = a ∨ y` give `x = y`;
 * - an element has at most one complement, which a BooleanAlgebra then gives each element.
 *
 * Examples: sets with union and intersection, `max` and `min` of any total order, divisors with the
 * least common multiple and the greatest common divisor. Subspaces of a vector space are a lattice that
 * breaks the law.
 *
 * ```kotlin
 * val schedule = DistributiveLattice.of<Int>(join = ::maxOf, meet = ::minOf)
 *
 * schedule.meet.over(deadline, schedule.join.over(first, second))
 * // the same as capping each option by the deadline first:
 * schedule.join.over(schedule.meet.over(deadline, first), schedule.meet.over(deadline, second))
 * ```
 */
public interface DistributiveLattice<A> : Lattice<A> {
    public companion object Factory {
        public fun <A> of(join: Semilattice<A>, meet: Semilattice<A>): DistributiveLattice<A> =
            object : DistributiveLattice<A> {
                override val join = join

                override val meet = meet
            }
    }
}
