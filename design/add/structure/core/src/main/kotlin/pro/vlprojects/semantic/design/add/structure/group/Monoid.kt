package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation
import pro.vlprojects.semantic.design.add.structure.operation.reduce

/**
 * Monoid is an algebraic structure `(S, ·, e)` such that `(S, ·)` is a [Semigroup] and `e ∈ S` is its
 * neutral element.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - neutral element: `e · a = a · e = a`.
 *
 * Consequences:
 * - the neutral element is unique: `e = e · e' = e'`;
 * - a fold of no operands has a value, `e`, so Monoid gives it for an empty collection where
 *   Semigroup rejects it; a fold of operands still takes `n - 1` operations, as `e · a` changes nothing.
 *
 * Monoid holds a value besides its operation, so it is built by [Factory.of].
 *
 * Examples: addition with `0`, multiplication with `1`, concatenation with the empty string.
 *
 * ```kotlin
 * val addition = Monoid.of(operation = Int::plus, neutral = 0)
 *
 * addition.over(1, 2, 3) // 6
 * addition.over(emptyList()) // 0
 * ```
 */
public interface Monoid<A> : Semigroup<A> {

    public val neutral: A

    /**
     * `n - 1` operations for `n` operands, in one pass of one iterator; no operands give the neutral
     * element, which joins no operand, as `e · a` changes nothing.
     */
    override fun over(operands: Iterable<A>): A {
        val iterator = operands.iterator()

        return when {
            iterator.hasNext() -> iterator.reduce(this)
            else -> neutral
        }
    }

    public companion object Factory {
        public fun <A> of(operation: AssociativeOperation<A>, neutral: A): Monoid<A> = object : Monoid<A> {
            override val neutral = neutral

            override fun invoke(left: A, right: A) = operation(left, right)
        }
    }
}
