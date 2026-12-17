package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.collection.Multiset

/**
 * Semilattice is an algebraic structure `(S, ·)` such that `(S, ·)` is a [Band] and a
 * [CommutativeSemigroup].
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - commutativity: `a · b = b · a`;
 * - idempotence: `a · a = a`.
 *
 * Consequences:
 * - neither the order of operands nor their repeats matter, `a · b · a = a · b`, so a fold depends
 *   only on the set of distinct operands;
 * - an operand delivered twice, or parts merged in any order and any number of times, give the same
 *   value, so replicas may exchange their states with at-least-once delivery and still agree;
 * - a fold of a multiset ignores the counts and takes `k - 1` operations for `k` distinct elements.
 *
 * Examples: `max`, `min`, union and intersection of sets, the greatest common divisor.
 *
 * ```kotlin
 * val roles = Semilattice<Set<String>> { left, right -> left + right }
 *
 * roles.over(team, project, team) // the roles of the team and the project, the team counted once
 * ```
 */
public fun interface Semilattice<A> : Band<A>, CommutativeSemigroup<A> {
    /**
     * `k - 1` operations for `k` distinct elements and no allocation per element: the counts are
     * skipped, as repeats change nothing. The inherited fold takes as many operations, as [repeat] of a
     * band takes none, but builds a repetition for each element.
     */
    override fun over(multiset: Multiset<A>): A = multiset
        .elements
        .let(::over)
}
