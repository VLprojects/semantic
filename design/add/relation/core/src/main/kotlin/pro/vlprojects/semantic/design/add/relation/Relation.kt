package pro.vlprojects.semantic.design.add.relation

/**
 * A binary relation on a set `S` is a subset `R ⊆ S × S`; `a R b` reads «`a` is in the relation `R`
 * with `b`». The set is given by the type `A`, and a relation is its test, so a lambda or a function
 * reference is a relation.
 *
 * Laws: none. A law is a subtype of its own: [ReflexiveRelation], [SymmetricRelation],
 * [AntisymmetricRelation], [TransitiveRelation].
 *
 * Consequences: without a law `a R b` says nothing of `b R a`, of `a R a`, nor of a chain
 * `a R b R c`.
 *
 * Examples: «divides», «is a parent of», «happened before».
 *
 * ```kotlin
 * val divides = Relation<Int> { left, right -> right % left == 0 }
 *
 * divides(3, 12) // true
 * divides(12, 3) // false
 * ```
 */
public fun interface Relation<A> : (A, A) -> Boolean
