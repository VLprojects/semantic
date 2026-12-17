package pro.vlprojects.semantic.design.add.structure.lattice

import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * BooleanAlgebra is an algebraic structure `(B, ∨, ∧, ¬, 0, 1)` such that `(B, ∨, ∧, 0, 1)` is a
 * [BoundedLattice] and a [DistributiveLattice], and `¬` gives each element its complement.
 *
 * Laws, for all `a, b, c ∈ B`:
 * - the laws of a [BoundedLattice] and of a [DistributiveLattice];
 * - complement: `a ∨ ¬a = 1` and `a ∧ ¬a = 0`.
 *
 * Consequences:
 * - the complement is unique and an involution: `¬¬a = a`, `¬0 = 1`, `¬1 = 0`;
 * - De Morgan's laws: `¬(a ∨ b) = ¬a ∧ ¬b` and `¬(a ∧ b) = ¬a ∨ ¬b`, so one operation and the
 *   complement give the other;
 * - difference and symmetric difference: `a ∖ b = a ∧ ¬b`, `a ⊕ b = (a ∧ ¬b) ∨ (¬a ∧ b)`; with `⊕`
 *   as addition and `∧` as multiplication it is a ring where `a · a = a`;
 * - every condition has a disjunctive normal form.
 *
 * Examples: booleans with `||`, `&&` and `!`; bit masks of flags with `or`, `and` and `inv`; subsets of
 * a finite set; predicates over one type.
 *
 * ```kotlin
 * val flags = BooleanAlgebra.of(
 *     join = BoundedSemilattice.of(operation = Long::or, neutral = 0L),
 *     meet = BoundedSemilattice.of(operation = Long::and, neutral = -1L),
 *     complement = UnaryOperation(Long::inv),
 * )
 *
 * flags.meet.over(granted, flags.complement.over(revoked)) // granted and not revoked
 * ```
 */
public interface BooleanAlgebra<A> : BoundedLattice<A>, DistributiveLattice<A> {

    override val join: BoundedSemilattice<A>

    override val meet: BoundedSemilattice<A>

    public val complement: UnaryOperation<A>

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
        public fun <A> of(
            join: BoundedSemilattice<A>,
            meet: BoundedSemilattice<A>,
            complement: UnaryOperation<A>,
        ): BooleanAlgebra<A> = object : BooleanAlgebra<A> {
            override val join = join.withZeroElement(meet.neutral)

            override val meet = meet.withZeroElement(join.neutral)

            override val complement = complement
        }
    }
}
