package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * Field is an algebraic structure `(F, +, ·, 0, 1, −, ⁻¹)` such that `(F, +, ·, 0, 1, −)` is a
 * [CommutativeRing], `0 ≠ 1` and `(F ∖ {0}, ·, 1, ⁻¹)` is an abelian group.
 *
 * Laws, for all `a, b, c ∈ F`:
 * - the laws of a [CommutativeRing];
 * - reciprocal: `a · a⁻¹ = 1` for every `a ≠ 0`; [reciprocal] of `0` is not defined;
 * - `0 ≠ 1`.
 *
 * Consequences:
 * - division: `a / b = a · b⁻¹` for `b ≠ 0`, so every equation `a · x = b` with `a ≠ 0` has the one
 *   solution `x = a⁻¹ · b`;
 * - no zero divisors: `a · b = 0` gives `a = 0` or `b = 0`, so zero is the only element a product
 *   stops at;
 * - cancellation: `a · x = a · y` with `a ≠ 0` gives `x = y`;
 * - integer powers: `a⁻ⁿ = (a⁻¹)ⁿ`.
 *
 * Examples: rationals, residues modulo a prime as in Reed–Solomon codes of QR codes and RAID-6,
 * `BigDecimal` with a `MathContext` only up to rounding. `Double` breaks the laws by rounding.
 *
 * ```kotlin
 * val prime = BigInteger.valueOf(1_000_000_007)
 * val residues = Field.of<BigInteger>(
 *     addition = AbelianGroup.of(
 *         operation = { left, right -> (left + right).mod(prime) },
 *         neutral = BigInteger.ZERO,
 *         inverse = UnaryOperation { operand -> operand.negate().mod(prime) },
 *     ),
 *     multiplication = CommutativeMonoid.of(operation = { left, right -> (left * right).mod(prime) }, neutral = BigInteger.ONE),
 *     reciprocal = UnaryOperation { operand -> operand.modInverse(prime) },
 * )
 *
 * residues.multiplication.over(a, residues.reciprocal.over(b)) // a / b modulo the prime
 * ```
 */
public interface Field<A> : CommutativeRing<A> {

    public val reciprocal: UnaryOperation<A>

    public companion object Factory {

        /**
         * Its [multiplication] makes use of the zero element, as in [CommutativeRing.of]:
         * - `over(operands)` takes at most `n − 1` operations and none past the first zero, at the cost of
         *   one `equals` per operand;
         * - `over(multiset)` takes `O(k log n)` operations, and none when the multiset holds zero, at the
         *   cost of one hash lookup;
         * - `repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost of one
         *   `equals`.
         */
        public fun <A> of(
            addition: AbelianGroup<A>,
            multiplication: CommutativeMonoid<A>,
            reciprocal: UnaryOperation<A>,
        ): Field<A> = object : Field<A> {
            override val addition = addition

            override val multiplication = multiplication.withZeroElement(addition.neutral)

            override val reciprocal = reciprocal
        }
    }
}
