package pro.vlprojects.semantic.design.add.relation

/**
 * An antisymmetric relation is a binary relation `R` on a set `S` such that two distinct elements are
 * never in the relation both ways.
 *
 * Laws, for all `a, b ∈ S`:
 * - antisymmetry: `a R b ∧ b R a ⇒ a = b`.
 *
 * Consequences: `a R b` and `b R a` together prove `a = b`, so a relation answered both ways is an
 * equality, without a call of `equals`.
 *
 * Examples: `≤`, inclusion of sets, «divides» on positive integers. «Has the same currency» breaks
 * the law: two payments in roubles are in the relation both ways and still differ.
 *
 * ```kotlin
 * val inclusion = AntisymmetricRelation<Set<String>> { left, right -> right.containsAll(left) }
 *
 * inclusion(setOf("read"), setOf("read")) // true both ways: the sets are equal
 * ```
 */
public fun interface AntisymmetricRelation<A> : Relation<A>
