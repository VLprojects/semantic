package pro.vlprojects.semantic.design.add.structure.action

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.ring.Field

/**
 * VectorSpace is an algebraic structure `(F, V, +, •)` such that `(F, V, +, •)` is a [Module] and its
 * scalars form a [Field].
 *
 * Laws, for all `r, s ∈ F` and `a, b ∈ V`:
 * - the laws of a [Module];
 * - the laws of a [Field] for [scalars].
 *
 * Consequences:
 * - a scaling by `r ≠ 0` is undone by `r⁻¹`: `r⁻¹ • (r • a) = a`, so it loses nothing;
 * - `r • a = 0` gives `r = 0` or `a = 0`;
 * - every vector space has a basis, and all its bases have one size, the dimension: a vector is its
 *   coordinates in a basis.
 *
 * Examples: points and displacements of a plane, budgets by category scaled by a share, signals scaled
 * by a gain, numbers up to rounding of a `BigDecimal` with a `MathContext`.
 *
 * ```kotlin
 * val budgets = VectorSpace.of<BigDecimal, Map<String, BigDecimal>>(
 *     scalars = decimals,
 *     addition = byCategory,
 *     scaling = Action { share, budget -> budget.mapValues { (_, amount) -> share * amount } },
 * )
 *
 * budgets.scaling.over(decimals.multiplication.inverse.over(share), budgets.scaling.over(share, plan))
 * // the plan again: a scaling by a share is undone by its inverse
 * ```
 */
public interface VectorSpace<F, V> : Module<F, V> {

    override val scalars: Field<F>

    public companion object Factory {

        /** Its [scaling] takes no operation by the scalar zero or one, as in [Module.of]. */
        public fun <F, V> of(scalars: Field<F>, addition: AbelianGroup<V>, scaling: Action<F, V>): VectorSpace<F, V> {
            val module = Module.of(scalars, addition, scaling)

            return object : VectorSpace<F, V> {
                override val scalars = scalars

                override val addition = addition

                override val scaling = module.scaling
            }
        }
    }
}
