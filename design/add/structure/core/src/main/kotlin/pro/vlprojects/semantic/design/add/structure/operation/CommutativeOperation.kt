package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A commutative operation is a binary operation `·` on a set `S` such that the order of two operands
 * does not change the value.
 *
 * Laws, for all `a, b ∈ S`:
 * - commutativity: `a · b = b · a`.
 *
 * Consequences: alone the law speaks of a pair only, and a fold of more operands still depends on
 * their order. With associativity the order of all operands stops to matter; see
 * CommutativeSemigroup.
 *
 * Examples: addition, `max`, the mean of two numbers. Concatenation breaks the law:
 * `"a" + "b" ≠ "b" + "a"`.
 *
 * ```kotlin
 * val mean = CommutativeOperation<Double> { left, right -> (left + right) / 2 }
 *
 * mean.over(2.0, 4.0) == mean.over(4.0, 2.0) // true
 * mean.over(2.0, 4.0, 8.0) == mean.over(8.0, 4.0, 2.0) // false: 5.5 and 4.0
 * ```
 */
public fun interface CommutativeOperation<A> : BinaryOperation<A>
