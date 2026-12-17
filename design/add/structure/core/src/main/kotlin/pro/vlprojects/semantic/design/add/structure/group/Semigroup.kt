package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

/**
 * Semigroup `(S, ·)` is an algebraic structure: a set with an associative operation,
 * `(a · b) · c = a · (b · c)`. The set is given by the type `A`, so Semigroup is its operation itself.
 *
 * Examples: concatenation of strings, addition, `max` of instants.
 *
 * ```kotlin
 * val latest = Semigroup<Instant>(::maxOf)
 *
 * latest.over(createdAt, paidAt, shippedAt) // the last moment of an order
 * latest.over(emptyList()) // IllegalArgumentException: no neutral element
 * ```
 *
 * Consequences of associativity: a fold may be split into parts, and [repeat] takes `O(log n)`
 * operations. Semigroup has no neutral element, so a fold of no operands is rejected; see [Monoid].
 */
public fun interface Semigroup<A> : AssociativeOperation<A>
