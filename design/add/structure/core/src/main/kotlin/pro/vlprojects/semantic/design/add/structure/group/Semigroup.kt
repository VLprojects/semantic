package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

/**
 * Semigroup `(S, ·)` is an algebraic structure: a set with an associative operation,
 * `(a · b) · c = a · (b · c)`. The set is given by the type `A`, so Semigroup is its operation
 * itself: concatenation, addition, `max`.
 *
 * Consequences of associativity: a fold may be split into parts, and [repeat] takes `O(log n)`
 * operations. Semigroup has no neutral element, so a fold of no operands is rejected; see [Monoid].
 */
public fun interface Semigroup<A> : AssociativeOperation<A>
