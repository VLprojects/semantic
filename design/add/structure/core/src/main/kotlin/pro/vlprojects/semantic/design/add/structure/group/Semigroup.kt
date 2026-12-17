package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

/**
 * Semigroup is an algebraic structure `(S, ·)` such that `·` is an associative binary operation on the
 * set `S`. The set is given by the type `A`, so Semigroup is its operation itself.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`.
 *
 * Consequences:
 * - a fold may be split into parts and the parts joined in their order;
 * - [repeat] takes `O(log n)` operations;
 * - there is no neutral element, so a fold of no operands is rejected; see [Monoid].
 *
 * Examples: concatenation of strings, addition, `max` of instants.
 *
 * ```kotlin
 * val latest = Semigroup<Instant>(::maxOf)
 *
 * latest.over(createdAt, paidAt, shippedAt) // the last moment of an order
 * latest.over(emptyList()) // IllegalArgumentException: no neutral element
 * ```
 */
public fun interface Semigroup<A> : AssociativeOperation<A>
