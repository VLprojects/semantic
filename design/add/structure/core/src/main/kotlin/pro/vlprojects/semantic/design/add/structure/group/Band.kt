package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * Band is an algebraic structure `(S, ·)` such that `(S, ·)` is a [Semigroup] and `·` is idempotent.
 *
 * Laws, for all `a, b, c ∈ S`:
 * - associativity: `(a · b) · c = a · (b · c)`;
 * - idempotence: `a · a = a`.
 *
 * Consequences:
 * - `a · a · … · a = a`, so [repeat] gives the operand itself in `O(1)`;
 * - `x · a · a = x · a`: an operand repeated in a row changes nothing, so the same update applied twice
 *   in a row is applied once. Repeats apart, `a · b · a`, still count; with commutativity they do not,
 *   see Semilattice.
 *
 * Examples: layers of Spring Boot settings, flattened to keys like `server.port`: `application.yaml`,
 * then a profile `application-prod.yaml`, then environment variables. A later layer overrides an
 * earlier one, `Map.plus`; the order of layers matters, and a profile listed twice, `prod,prod`, is
 * applied once.
 *
 * ```kotlin
 * val overlay = Band<Map<String, String>> { left, right -> left + right }
 *
 * overlay.over(application, applicationProd, environment) // the environment overrides the profile
 * overlay.over(application, applicationProd, applicationProd) // prod,prod is the same as prod
 * ```
 */
public fun interface Band<A> : Semigroup<A>, IdempotentOperation<A> {

    /**
     * `O(1)`, no operation for any [times]: the operand itself. Associativity gives `O(log times)` and
     * idempotence `O(1)`, both with the same value, so Band takes idempotence.
     */
    override fun repeat(times: Int): UnaryOperation<A> = super<IdempotentOperation>.repeat(times)
}
