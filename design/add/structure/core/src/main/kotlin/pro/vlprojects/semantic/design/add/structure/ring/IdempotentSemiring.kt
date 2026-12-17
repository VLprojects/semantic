package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement

/**
 * IdempotentSemiring, or dioid, is an algebraic structure `(R, +, ·, 0, 1)` such that `(R, +, ·, 0, 1)` is a
 * [Semiring] and `(R, +, 0)` is a [BoundedSemilattice].
 *
 * Laws, for all `a, b, c ∈ R`:
 * - the laws of a [Semiring];
 * - idempotence of addition: `a + a = a`.
 *
 * Consequences:
 * - addition orders the carrier: `a ≤ b ⇔ a + b = b` is a partial order with `0` at the bottom, and
 *   both operations keep it: `a ≤ b ⇒ a + c ≤ b + c` and `a · c ≤ b · c`;
 * - a sum is the best of its terms, so a duplicate term changes nothing and a retried or repeated
 *   path is harmless;
 * - addition has no inverse besides `0`: `a + b = 0 ⇒ a = b = 0`, so an idempotent semiring is never a
 *   [Ring], unless it has the one element;
 * - one algorithm answers many path questions, the choice of the dioid picks the question: matrix
 *   multiplication and the Floyd–Warshall method over `(min, +)` find the shortest paths, over
 *   `(max, min)` the widest, over `(max, ·)` the most reliable, over `(∨, ∧)` tell whether a path exists.
 *
 * Examples: `(min, +)` over numbers with `+∞` — the tropical semiring, `(max, +)` with `−∞`,
 * `(max, min)`, booleans with `∨` and `∧`, sets with `∪` and `∩`, languages with union and
 * concatenation.
 *
 * ```kotlin
 * val shortest = IdempotentSemiring.of(
 *     addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = Double.POSITIVE_INFINITY),
 *     multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
 * )
 *
 * shortest.addition.over(routes.map(shortest.multiplication::over)) // the length of the shortest route
 * ```
 */
public interface IdempotentSemiring<A> : Semiring<A> {

    override val addition: BoundedSemilattice<A>

    public companion object Factory {

        /**
         * Its [multiplication] makes use of the zero element, as `0 · a = a · 0 = 0`:
         * - `over(operands)` takes at most `n − 1` operations and none past the first zero, at the cost of
         *   one `equals` per operand;
         * - `repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost of one
         *   `equals`.
         */
        public fun <A> of(addition: BoundedSemilattice<A>, multiplication: Monoid<A>): IdempotentSemiring<A> =
            object : IdempotentSemiring<A> {
                override val addition = addition

                override val multiplication = multiplication.withZeroElement(addition.neutral)
            }
    }
}
