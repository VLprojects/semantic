package pro.vlprojects.semantic.design.add.relation

/**
 * A transitive relation is a binary relation `R` on a set `S` such that a chain of the relation gives
 * the relation between its ends.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - transitivity: `a R b ∧ b R c ⇒ a R c`.
 *
 * Consequences: a chain `a R b R c` needs no test of `a R c`, so a sorted sequence is checked by its
 * `n - 1` neighbours instead of all `n(n - 1) / 2` pairs.
 *
 * Examples: `<`, `≤`, «is an ancestor of», «happened before». «Is a parent of» breaks the law: a
 * parent of a parent is a grandparent.
 *
 * ```kotlin
 * val before = TransitiveRelation<Instant> { left, right -> left.isBefore(right) }
 *
 * before(createdAt, paidAt) && before(paidAt, shippedAt) // so before(createdAt, shippedAt)
 * ```
 */
public fun interface TransitiveRelation<A> : Relation<A>
