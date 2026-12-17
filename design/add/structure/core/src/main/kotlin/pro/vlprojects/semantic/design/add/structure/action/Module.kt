package pro.vlprojects.semantic.design.add.structure.action

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.operation.ExternalOperation
import pro.vlprojects.semantic.design.add.structure.ring.Ring

/**
 * Module is an algebraic structure `(R, M, +, •)` such that `R` is a [Ring] of scalars, `(M, +, 0)`
 * is an [AbelianGroup] and `• : R × M → M` is a scalar multiplication from the left.
 *
 * Laws, for all `r, s ∈ R` and `a, b ∈ M`:
 * - the laws of a [Ring] for [scalars] and of an [AbelianGroup] for [addition];
 * - `r • (a + b) = r • a + r • b`;
 * - `(r + s) • a = r • a + s • a`;
 * - `(r · s) • a = r • (s • a)`;
 * - `1 • a = a`.
 *
 * Consequences:
 * - `0 • a = 0`, `r • 0 = 0` and `(−1) • a = −a`;
 * - a linear combination `r₁ • a₁ + … + rₙ • aₙ` is defined, and a map that keeps sums and scalar
 *   multiples keeps every linear combination;
 * - over a commutative ring the scalars act from both sides alike; over a field a module is a vector
 *   space.
 *
 * Examples: vectors of numbers, stock counted by item, amounts of money by currency scaled by a rate,
 * an abelian group as a module over the integers, where `n • a = a + … + a`.
 *
 * ```kotlin
 * val stock = Module.of<Long, Map<String, Long>>(
 *     scalars = integers,
 *     addition = AbelianGroup.of(
 *         operation = { left, right -> (left.keys + right.keys).associateWith { item -> left.getOrDefault(item, 0L) + right.getOrDefault(item, 0L) } },
 *         neutral = emptyMap(),
 *         inverse = UnaryOperation { counts -> counts.mapValues { (_, count) -> -count } },
 *     ),
 *     scalarMultiplication = ExternalOperation { times, counts -> counts.mapValues { (_, count) -> times * count } },
 * )
 *
 * stock.scalarMultiplication.over(12L, box) // twelve boxes
 * ```
 */
public interface Module<R, M> {

    public val scalars: Ring<R>

    public val addition: AbelianGroup<M>

    public val scalarMultiplication: ExternalOperation<R, M>

    public companion object Factory {

        /**
         * Its [scalarMultiplication] makes use of `0 • a = 0` and `1 • a = a`: by the scalar zero or one
         * it takes no operation, at the cost of at most two `equals` per call.
         */
        public fun <R, M> of(
            scalars: Ring<R>,
            addition: AbelianGroup<M>,
            scalarMultiplication: ExternalOperation<R, M>,
        ): Module<R, M> {
            val zero = scalars.addition.neutral
            val one = scalars.multiplication.neutral

            return object : Module<R, M> {
                override val scalars = scalars

                override val addition = addition

                override val scalarMultiplication = ExternalOperation<R, M> { scalar, element ->
                    when (scalar) {
                        zero -> addition.neutral
                        one -> element
                        else -> scalarMultiplication(scalar, element)
                    }
                }
            }
        }
    }
}
