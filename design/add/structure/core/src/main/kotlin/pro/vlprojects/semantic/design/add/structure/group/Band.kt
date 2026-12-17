package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * Band `(S, ·)` is an algebraic structure: a [Semigroup] with an idempotent operation,
 * `a · a = a`. Examples: the first operand `a · b = a`, the last one `a · b = b` as
 * last-write-wins, `max`.
 *
 * Consequences:
 * - `a · a · … · a = a`, so [repeat] gives the operand itself;
 * - `x · a · a = x · a`: an operand repeated in a row changes nothing, so an update delivered twice in
 *   a row is applied once. Repeats apart, `a · b · a`, still count; with commutativity they do not,
 *   see Semilattice.
 */
public fun interface Band<A> : Semigroup<A>, IdempotentOperation<A> {

    /**
     * Both laws give a way to repeat, binary exponentiation in `O(log times)` and the operand itself in
     * `O(1)`, and both give the same value; Band takes the faster one, with no operation.
     */
    override fun repeat(times: Int): UnaryOperation<A> = super<IdempotentOperation>.repeat(times)
}
