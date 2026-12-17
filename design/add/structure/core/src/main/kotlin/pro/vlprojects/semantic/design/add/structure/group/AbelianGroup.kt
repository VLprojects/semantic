package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * AbelianGroup is an algebraic structure `(S, +, 0, −)` such that `(S, +, 0, −)` is a [Group] and
 * `(S, +, 0)` is a [CommutativeMonoid].
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a + b) + c = a + (b + c)`;
 * - commutativity: `a + b = b + a`;
 * - neutral element: `0 + a = a + 0 = a`;
 * - inverse element: `a + (−a) = (−a) + a = 0`.
 *
 * Consequences:
 * - every change is reversible, and changes are reversed in any order: `−(a + b) = (−a) + (−b)`;
 * - a change and its reversal may arrive in any order and still cancel, so a balance is the fold of
 *   its changes however they are delivered;
 * - a fold by a multiset takes `O(k log n)` operations, and no operands give `0`.
 *
 * Examples: addition of integers or of money in one currency with negation, multiplication of
 * non-zero fractions with the reciprocal, symmetric difference of sets where each set is its own
 * inverse.
 *
 * ```kotlin
 * val balance = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus))
 *
 * balance.over(deposit, withdrawal, balance.inverse.over(deposit)) // withdrawal: the deposit is reversed
 * ```
 */
public interface AbelianGroup<A> : Group<A>, CommutativeMonoid<A> {
    public companion object Factory {
        public fun <A> of(
            operation: CommutativeSemigroup<A>,
            neutral: A,
            inverse: UnaryOperation<A>,
        ): AbelianGroup<A> = object : AbelianGroup<A> {
            override val neutral = neutral

            override val inverse = inverse

            override fun invoke(left: A, right: A) = operation(left, right)
        }
    }
}
