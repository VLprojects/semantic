package pro.vlprojects.semantic.design.add.relation.equivalence

import pro.vlprojects.semantic.design.add.relation.ReflexiveRelation
import pro.vlprojects.semantic.design.add.relation.SymmetricRelation
import pro.vlprojects.semantic.design.add.relation.TransitiveRelation

/**
 * Equivalence is a binary relation `~` on a set `S` that is reflexive, symmetric and transitive: when
 * two elements count as the same. The relation is the test `a ~ b` itself, so a lambda is an
 * equivalence.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - reflexivity: `a ~ a`;
 * - symmetry: `a ~ b ⇒ b ~ a`;
 * - transitivity: `a ~ b ∧ b ~ c ⇒ a ~ c`.
 *
 * Consequences:
 * - `S` splits into classes of equivalence: every element lies in exactly one class, and two
 *   elements are equivalent exactly when their classes coincide;
 * - an equivalence [by] a key splits `S` as `groupBy` of the same key does.
 *
 * This is not the connective `iff` of two predicates: that one compares the answers of two
 * predicates, this one compares two values.
 *
 * Examples: equality, strings without regard to case, amounts in one currency, numbers by a modulus.
 * «Differs by less than one» breaks transitivity: `0 ~ 0.6` and `0.6 ~ 1.2`, but not `0 ~ 1.2`.
 *
 * ```kotlin
 * val sameCurrency = Equivalence.by(Money::currency)
 * val ignoringCase = Equivalence<String> { left, right -> left.equals(right, ignoreCase = true) }
 *
 * sameCurrency(rub100, rub5) // true
 * ignoringCase.isEquivalent("Rub", "RUB") // true
 * ```
 */
public fun interface Equivalence<A> :
    ReflexiveRelation<A>,
    SymmetricRelation<A>,
    TransitiveRelation<A> {

    /** One test: `a ~ b`, the relation itself. */
    public fun isEquivalent(left: A, right: A): Boolean = invoke(left, right)

    public companion object Factory {
        /** `a ~ b` exactly when `a == b`, as `Equivalence.equals()` of Guava. */
        public fun <A> equality(): Equivalence<A> = Equivalence { left, right -> left == right }

        /** `a ~ b` exactly when `a === b`, as `Equivalence.identity()` of Guava. */
        public fun <A> identity(): Equivalence<A> = Equivalence { left, right -> left === right }

        /** Two calls of [key] per test: `a ~ b` exactly when `key(a) == key(b)`, as `onResultOf` of Guava. */
        public fun <A, K> by(key: (A) -> K): Equivalence<A> = Equivalence { left, right -> key(left) == key(right) }
    }
}
