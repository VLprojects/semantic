package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement

/**
 * Ring is an algebraic structure `(R, +, ·, 0, 1, −)` such that `(R, +, ·, 0, 1)` is a [Semiring] and
 * `(R, +, 0, −)` is an [AbelianGroup].
 *
 * Laws, for all `a, b, c ∈ R`:
 * - the laws of an [AbelianGroup] for [addition] and of a [Monoid] for [multiplication];
 * - distributivity: `a · (b + c) = a · b + a · c` and `(a + b) · c = a · c + b · c`.
 *
 * Consequences:
 * - annihilation is no longer a law but follows: `0 · a = (0 + 0) · a = 0 · a + 0 · a`, so `0 · a = 0`;
 *   a product still stops at the first zero;
 * - signs: `(−a) · b = a · (−b) = −(a · b)` and `(−a) · (−b) = a · b`;
 * - subtraction: `a − b = a + (−b)`, so every equation `a + x = b` has the one solution `x = b − a`.
 *
 * Examples: integers, polynomials, residues modulo `n` as in a hash or a clock, square matrices where
 * multiplication is not commutative.
 *
 * ```kotlin
 * val integers = Ring.of(
 *     addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
 *     multiplication = Monoid.of(operation = Long::times, neutral = 1L),
 * )
 *
 * integers.multiplication.over(integers.addition.inverse.over(3L), 4L) // −12, as −(3 · 4)
 * ```
 */
public interface Ring<A> : Semiring<A> {

    override val addition: AbelianGroup<A>

    public companion object Factory {

        /**
         * Its [multiplication] makes use of the zero element, as `0 · a = a · 0 = 0`:
         * - `over(operands)` takes at most `n − 1` operations and none past the first zero, at the cost of
         *   one `equals` per operand;
         * - `repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost of one
         *   `equals`.
         */
        public fun <A> of(addition: AbelianGroup<A>, multiplication: Monoid<A>): Ring<A> = object : Ring<A> {
            override val addition = addition

            override val multiplication = multiplication.withZeroElement(addition.neutral)
        }
    }
}
