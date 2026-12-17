package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.IdempotentOperation
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

public fun interface Band<A> : Semigroup<A>, IdempotentOperation<A> {
    // Idempotence gives the operand itself, faster than binary exponentiation of associativity
    override fun repeat(times: Int): UnaryOperation<A> = super<IdempotentOperation>.repeat(times)
}
