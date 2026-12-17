package pro.vlprojects.semantic.design.add.structure.operation

/**
 * An external binary operation of a set `L` on a set `R` is a map `• : L × R → R`: an element of `L`
 * moves an element of `R` within `R`, as opposed to a [BinaryOperation], whose operands are of one set.
 * The sets are given by the types `L` and `R`; a lambda or a function reference is an external
 * operation. An action of a group is an external operation that keeps the group laws.
 *
 * Laws: none. A structure that holds an external operation states its laws: a [Module][pro.vlprojects.semantic.design.add.structure.action.Module]
 * for scalar multiplication, a [Torsor][pro.vlprojects.semantic.design.add.structure.action.Torsor] for a
 * shift.
 *
 * Consequences: the operands are of different types, so they are never swapped by mistake and an
 * element of `R` is never added to another by an operation meant to move it.
 *
 * Examples: a duration shifts an instant, a rate scales an amount, a permutation moves positions.
 *
 * ```kotlin
 * val shift = ExternalOperation<Duration, Instant> { duration, instant -> instant.plus(duration) }
 *
 * shift.over(Duration.ofDays(30), issuedAt) // the expiry
 * ```
 */
public fun interface ExternalOperation<L, R> : (L, R) -> R {

    /** One operation: `left • right`. */
    public fun over(left: L, right: R): R = invoke(left, right)
}
