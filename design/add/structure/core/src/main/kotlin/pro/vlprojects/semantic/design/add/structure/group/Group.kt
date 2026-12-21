package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * Group is an algebraic structure `(S, ·, e, ⁻¹)` such that `(S, ·, e)` is a [Monoid] and `⁻¹` gives
 * each element its inverse.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - neutral element: `e · a = a · e = a`;
 * - inverse element: `a · a⁻¹ = a⁻¹ · a = e`.
 *
 * Consequences:
 * - every change is reversible: `x · a · a⁻¹ = x`;
 * - the inverse of a composition reverses the order: `(a · b)⁻¹ = b⁻¹ · a⁻¹`, so changes are reversed
 *   from the last one, as in an undo stack;
 * - the inverse is unique and `(a⁻¹)⁻¹ = a`;
 * - cancellation: `a · x = a · y` gives `x = y`, so `a · x = b` has the one solution `x = a⁻¹ · b`.
 *
 * Group holds a neutral element and an inverse besides its operation, so it is built by [Factory.of].
 *
 * Examples: permutations under composition, rotations of a cube, invertible matrices under
 * multiplication; the order of operands matters in them. With commutativity it is AbelianGroup:
 * addition of integers with negation.
 *
 * ```kotlin
 * val reorders = Group.of<List<Int>>(
 *     operation = { first, second -> first.map(second::get) },
 *     neutral = listOf(0, 1, 2),
 *     inverse = UnaryOperation { order -> order.indices.sortedBy(order::get) },
 * )
 *
 * reorders.over(swap, rotate, reorders.inverse.over(rotate), reorders.inverse.over(swap)) // [0, 1, 2]
 * ```
 */
public interface Group<A> : Monoid<A> {

    public val inverse: UnaryOperation<A>

    public companion object Factory {
        public fun <A> of(operation: AssociativeOperation<A>, neutral: A, inverse: UnaryOperation<A>): Group<A> =
            object : Group<A> {
                override val neutral = neutral

                override val inverse = inverse

                override fun invoke(left: A, right: A) = operation(left, right)
            }
    }
}
