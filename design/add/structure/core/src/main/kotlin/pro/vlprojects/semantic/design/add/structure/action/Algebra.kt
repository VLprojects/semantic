package pro.vlprojects.semantic.design.add.structure.action

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.withZeroElement
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.ring.CommutativeRing
import pro.vlprojects.semantic.design.add.structure.ring.Ring

/**
 * Algebra over a commutative ring is an algebraic structure `(R, A, +, ·, •)` such that `(R, A, +, •)`
 * is a [Module] over a [CommutativeRing] of scalars, `(A, +, ·)` is a [Ring] and the scalars pass
 * through a product.
 *
 * Laws, for all `r ∈ R` and `a, b ∈ A`:
 * - the laws of a [Module] and of a [Ring], with one [addition] for both;
 * - compatibility: `r • (a · b) = (r • a) · b = a · (r • b)`.
 *
 * Consequences:
 * - scalars may be gathered out of a product: `(r • a) · (s • b) = (r · s) • (a · b)`;
 * - `r ↦ r • 1` maps the scalars into the algebra, where they commute with every element;
 * - over a field it is an algebra over a field: a vector space whose vectors are also multiplied.
 *
 * Examples: square matrices over numbers, polynomials over a ring, complex numbers over the reals,
 * functions into a ring with pointwise operations, a Boolean ring over `{0, 1}`, which is a
 * [BooleanAlgebra][pro.vlprojects.semantic.design.add.structure.lattice.BooleanAlgebra] seen as a
 * ring.
 *
 * ```kotlin
 * val matrices = Algebra.of<Long, Matrix>(
 *     scalars = integers,
 *     addition = AbelianGroup.of(operation = Matrix::plus, neutral = Matrix.ZERO, inverse = UnaryOperation(Matrix::unaryMinus)),
 *     multiplication = Monoid.of(operation = Matrix::times, neutral = Matrix.IDENTITY),
 *     scaling = Action { scalar, matrix -> matrix * scalar },
 * )
 *
 * matrices.multiplication.over(matrices.scaling.over(2L, rotation), shear)
 * // the same as matrices.scaling.over(2L, matrices.multiplication.over(rotation, shear))
 * ```
 */
public interface Algebra<R, A> :
    Module<R, A>,
    Ring<A> {

    override val scalars: CommutativeRing<R>

    public companion object Factory {

        /**
         * Its [scaling] takes no operation by the scalar zero or one, as in [Module.of], and its
         * [multiplication] makes use of the zero element, as in [Ring.of]:
         * - `over(operands)` takes at most `n − 1` operations and none past the first zero, at the cost of
         *   one `equals` per operand;
         * - `repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost of one
         *   `equals`.
         */
        public fun <R, A> of(
            scalars: CommutativeRing<R>,
            addition: AbelianGroup<A>,
            multiplication: Monoid<A>,
            scaling: Action<R, A>,
        ): Algebra<R, A> {
            val module = Module.of(scalars, addition, scaling)

            return object : Algebra<R, A> {
                override val scalars = scalars

                override val addition = addition

                override val multiplication = multiplication.withZeroElement(addition.neutral)

                override val scaling = module.scaling
            }
        }
    }
}
