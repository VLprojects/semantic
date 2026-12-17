package pro.vlprojects.semantic.design.add.relation

/**
 * A symmetric relation is a binary relation `R` on a set `S` such that the order of two elements
 * does not change the answer.
 *
 * Laws, for all `a, b ∈ S`:
 * - symmetry: `a R b ⇒ b R a`.
 *
 * Consequences: `a R b = b R a`, so a pair needs one test, not two, and the pairs of `n` elements need
 * `n(n - 1) / 2` tests instead of `n(n - 1)`.
 *
 * Examples: «has the same currency», «is a neighbour of», «overlaps». `≤` breaks the law:
 * `1 ≤ 2`, but not `2 ≤ 1`.
 *
 * ```kotlin
 * val overlaps = SymmetricRelation<ClosedRange<Int>> { left, right ->
 *     left.start <= right.endInclusive && right.start <= left.endInclusive
 * }
 *
 * overlaps(1..5, 4..9) == overlaps(4..9, 1..5) // true
 * ```
 */
public fun interface SymmetricRelation<A> : Relation<A>
