package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.group.Monoid

/**
 * Semiring is an algebraic structure `(R, +, ·, 0, 1)` such that `(R, +, 0)` is a [CommutativeMonoid],
 * `(R, ·, 1)` is a [Monoid], multiplication distributes over addition and `0` annihilates.
 *
 * Laws, for all `a, b, c ∈ R`:
 * - the laws of a [CommutativeMonoid] for [addition] and of a [Monoid] for [multiplication];
 * - distributivity: `a · (b + c) = a · b + a · c` and `(a + b) · c = a · c + b · c`;
 * - annihilation: `0 · a = a · 0 = 0`.
 *
 * Consequences:
 * - a sum of products may be factored and expanded, so one algorithm over a semiring answers many
 *   questions: matrix multiplication over `(+, ·)` counts paths in a graph, over `(∨, ∧)` tells
 *   whether a path exists, over `(min, +)` finds the shortest one;
 * - a product with a zero factor is zero, so [multiplication] stops a product at the first zero.
 *
 * Both operations may have the type of `R`, so they are told apart by name, not by type, and
 * Semiring is built by [Factory.of].
 *
 * Examples: natural numbers with `+` and `·`, booleans with `∨` and `∧`, `min` and `+` over numbers
 * with infinity.
 *
 * ```kotlin
 * val reachability = Semiring.of(
 *     addition = CommutativeMonoid.of(operation = Boolean::or, neutral = false),
 *     multiplication = Monoid.of(operation = Boolean::and, neutral = true),
 * )
 *
 * reachability.addition.over(routes.map(reachability.multiplication::over)) // is any route open
 * ```
 */
public interface Semiring<A> {

    public val addition: CommutativeMonoid<A>

    public val multiplication: Monoid<A>

    public companion object Factory {

        /**
         * The [multiplication] it holds stops a product at the first zero, as `0 · a = a · 0 = 0`: no
         * operation is made past it, at the cost of one `equals` per operand.
         */
        public fun <A> of(addition: CommutativeMonoid<A>, multiplication: Monoid<A>): Semiring<A> =
            object : Semiring<A> {
                override val addition = addition

                override val multiplication = object : Monoid<A> {
                    override val neutral = multiplication.neutral

                    override fun invoke(left: A, right: A) = multiplication(left, right)

                    override fun over(operands: Iterable<A>): A {
                        val iterator = operands.iterator()
                        if (!iterator.hasNext()) {
                            return neutral
                        }

                        var result = iterator.next()
                        while (result != addition.neutral && iterator.hasNext()) {
                            result = invoke(result, iterator.next())
                        }

                        return result
                    }
                }
            }
    }
}
