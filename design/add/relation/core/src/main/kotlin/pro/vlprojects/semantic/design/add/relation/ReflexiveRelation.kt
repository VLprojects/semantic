package pro.vlprojects.semantic.design.add.relation

/**
 * A reflexive relation is a binary relation `R` on a set `S` such that every element is in the
 * relation with itself.
 *
 * Laws, for all `a ∈ S`:
 * - reflexivity: `a R a`.
 *
 * Consequences: `a R a` needs no test, so a relation built of reflexive ones may answer `true` for
 * equal operands at once.
 *
 * Examples: `≤`, «divides» on positive integers, «has the same currency». `<` breaks the law:
 * `1 < 1` is false.
 *
 * ```kotlin
 * val sameCurrency = ReflexiveRelation<Money> { left, right -> left.currency == right.currency }
 *
 * sameCurrency(payment, payment) // true for any payment
 * ```
 */
public fun interface ReflexiveRelation<A> : Relation<A>
