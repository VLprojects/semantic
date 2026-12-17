package pro.vlprojects.semantic.design.add.structure.action

import pro.vlprojects.semantic.design.add.structure.group.Group
import pro.vlprojects.semantic.design.add.structure.operation.Action

/**
 * Torsor is an algebraic structure `(G, X, •, −)` such that `(G, ·, e)` is a [Group], `• : G × X → X`
 * is its shift of `X`, an action of the group called a translation in an affine space, and every two
 * points of `X` differ by exactly one element of `G`.
 *
 * Laws, for all `g, h ∈ G` and `x, y ∈ X`:
 * - the laws of a [Group] for [group];
 * - `e • x = x` and `(g · h) • x = g • (h • x)`;
 * - `difference(y, x) • x = y`, and `g • x = y` holds for no other `g`.
 *
 * Consequences:
 * - points are never combined with each other, only moved: an instant plus an instant has no meaning,
 *   an instant plus a duration has;
 * - `difference(x, x) = e` and `difference(z, y) · difference(y, x) = difference(z, x)`, so the
 *   differences of a path add up to the difference of its ends;
 * - once a point is chosen as the origin, points and group elements are in one-to-one correspondence,
 *   with no point preferred before the choice.
 *
 * Examples: instants and durations, dates and periods, positions and offsets of a file, versions of a
 * log and the number of entries between them, points and vectors of an affine space.
 *
 * ```kotlin
 * val time = Torsor.of<Duration, Instant>(
 *     group = AbelianGroup.of(operation = Duration::plus, neutral = Duration.ZERO, inverse = UnaryOperation(Duration::negated)),
 *     shift = Action { duration, instant -> instant.plus(duration) },
 *     difference = { later, earlier -> Duration.between(earlier, later) },
 * )
 *
 * time.difference(finishedAt, startedAt) // how long it took
 * time.shift.over(Duration.ofDays(30), issuedAt) // the expiry
 * ```
 */
public interface Torsor<G, X> {

    public val group: Group<G>

    public val shift: Action<G, X>

    /** The one element of the [group] that moves [right] to [left]: `difference(left, right) • right = left`. */
    public fun difference(left: X, right: X): G

    public companion object Factory {

        /**
         * Its [shift] by the neutral element takes no operation, as `e • x = x`, and the [difference] of
         * a point with itself takes none, as `difference(x, x) = e`, at the cost of one `equals` per call.
         */
        public fun <G, X> of(group: Group<G>, shift: Action<G, X>, difference: (X, X) -> G): Torsor<G, X> =
            object : Torsor<G, X> {
                override val group = group

                override val shift = Action<G, X> { element, point ->
                    when (element) {
                        group.neutral -> point
                        else -> shift(element, point)
                    }
                }

                override fun difference(left: X, right: X) = when (left) {
                    right -> group.neutral
                    else -> difference(left, right)
                }
            }
    }
}
