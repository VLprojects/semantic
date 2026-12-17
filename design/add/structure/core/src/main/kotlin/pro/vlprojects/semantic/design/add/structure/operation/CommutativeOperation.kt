package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation with the law of commutativity, `a · b = b · a`.
 *
 * Examples: addition, `max`, the mean of two numbers. Concatenation breaks the law:
 * `"a" + "b" ≠ "b" + "a"`.
 *
 * ```kotlin
 * val mean = CommutativeOperation<Double> { left, right -> (left + right) / 2 }
 *
 * mean.over(2.0, 4.0) == mean.over(4.0, 2.0) // true
 * ```
 *
 * Alone the law speaks of a pair only: a fold still depends on the order of operands, as the mean of
 * two numbers shows, `mean.over(2.0, 4.0, 8.0) ≠ mean.over(8.0, 4.0, 2.0)`. With associativity the
 * order of all operands stops to matter; see CommutativeSemigroup.
 */
public fun interface CommutativeOperation<A> : BinaryOperation<A>
