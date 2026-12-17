package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement

/**
 * CommutativeRing is an algebraic structure `(R, +, ·, 0, 1, −)` such that `(R, +, ·, 0, 1, −)` is a
 * [Ring] and a [CommutativeSemiring].
 *
 * Laws, for all `a, b, c ∈ R`:
 * - the laws of a [Ring];
 * - commutativity of multiplication: `a · b = b · a`.
 *
 * Consequences:
 * - one distributive law gives the other: `(a + b) · c = c · (a + b) = c · a + c · b`;
 * - the order of factors is free, so equal factors may be gathered, `a · b · a = a² · b`, and a product
 *   of a [Multiset] takes `O(k log n)` operations;
 * - school algebra holds: `(a + b)² = a² + 2ab + b²`, `a² − b² = (a − b) · (a + b)`, and a polynomial
 *   is evaluated by Horner's rule.
 *
 * Examples: integers, residues modulo `n`, polynomials, `BigDecimal` with its arithmetic. Square
 * matrices are a ring that breaks the law.
 *
 * ```kotlin
 * val integers = CommutativeRing.of(
 *     addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
 *     multiplication = CommutativeMonoid.of(operation = Long::times, neutral = 1L),
 * )
 *
 * integers.multiplication.over(Multiset.of(2L to 10, 3L to 5)) // 2¹⁰ · 3⁵ in about ten operations
 * ```
 */
public interface CommutativeRing<A> : Ring<A>, CommutativeSemiring<A> {

    override val multiplication: CommutativeMonoid<A>

    public companion object Factory {

        /**
         * Its [multiplication] makes use of the zero element, as `0 · a = a · 0 = 0`:
         * - `over(operands)` takes at most `n − 1` operations and none past the first zero, at the cost of
         *   one `equals` per operand;
         * - `over(multiset)` takes `O(k log n)` operations, and none when the multiset holds zero, at the
         *   cost of one hash lookup;
         * - `repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost of one
         *   `equals`.
         */
        public fun <A> of(addition: AbelianGroup<A>, multiplication: CommutativeMonoid<A>): CommutativeRing<A> =
            object : CommutativeRing<A> {
                override val addition = addition

                override val multiplication = multiplication.withZeroElement(addition.neutral)
            }
    }
}
