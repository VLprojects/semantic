package pro.vlprojects.semantic.design.add.structure.lattice

import pro.vlprojects.semantic.design.add.structure.group.Semilattice

/**
 * Lattice is an algebraic structure `(L, ∨, ∧)` such that `(L, ∨)` and `(L, ∧)` are semilattices
 * bound by the laws of absorption. `∨` is the join, `∧` is the meet.
 *
 * Laws, for all `a, b, c ∈ L`:
 * - the laws of a [Semilattice] for [join] and for [meet]: associativity, commutativity,
 *   idempotence;
 * - absorption: `a ∨ (a ∧ b) = a` and `a ∧ (a ∨ b) = a`.
 *
 * Consequences:
 * - the two operations define one order: `a ≤ b` exactly when `a ∨ b = b`, exactly when `a ∧ b = a`;
 *   `a ∨ b` is the least element above both, `a ∧ b` the greatest below both;
 * - duality: swapping [join] and [meet] gives a lattice again, so every law holds with `∨` and `∧`
 *   swapped;
 * - idempotence follows from absorption: `a ∨ a = a ∨ (a ∧ (a ∨ a)) = a`.
 *
 * Both operations have the type of `L`, so they are told apart by name, not by type, and Lattice is
 * built by [Factory.of].
 *
 * Examples: sets of access rights with union and intersection, `max` and `min`, divisors with the
 * least common multiple and the greatest common divisor.
 *
 * ```kotlin
 * val rights = Lattice.of<Set<String>>(
 *     join = { left, right -> left + right },
 *     meet = { left, right -> left intersect right },
 * )
 *
 * rights.join.over(editor, reviewer) // what either role may do
 * rights.meet.over(editor, reviewer) // what both roles may do
 * ```
 */
public interface Lattice<A> {

    public val join: Semilattice<A>

    public val meet: Semilattice<A>

    public companion object Factory {
        public fun <A> of(join: Semilattice<A>, meet: Semilattice<A>): Lattice<A> = object : Lattice<A> {
            override val join = join

            override val meet = meet
        }
    }
}
