package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

/**
 * Monoid `(S, ·, e)` is an algebraic structure: a [Semigroup] with a neutral element,
 * `e · a = a · e = a`.
 *
 * Examples: addition with `0`, multiplication with `1`, concatenation with the empty string.
 *
 * ```kotlin
 * val addition = Monoid.of(operation = Int::plus, neutral = 0)
 *
 * addition.over(1, 2, 3) // 6
 * addition.over(emptyList()) // 0
 * ```
 *
 * Consequence: a fold of no operands has a value, the neutral element, so Monoid folds from it and
 * gives it for an empty collection where Semigroup rejects it. Monoid holds a value besides its
 * operation, so it is built by [Factory.of].
 */
public interface Monoid<A> : Semigroup<A> {

    public val neutral: A

    /** Folds [operands] from the neutral element; no operands give it. */
    override fun over(operands: Iterable<A>): A = operands.fold(neutral, this)

    public companion object Factory {
        public fun <A> of(operation: AssociativeOperation<A>, neutral: A): Monoid<A> = object : Monoid<A> {
            override val neutral = neutral

            override fun invoke(left: A, right: A) = operation(left, right)
        }
    }
}
