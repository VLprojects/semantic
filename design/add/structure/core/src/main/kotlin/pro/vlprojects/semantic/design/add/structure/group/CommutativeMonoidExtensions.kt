package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.operation.reduce

internal fun <A> CommutativeMonoid<A>.withZeroElement(zero: A): CommutativeMonoid<A> {
    val monoid = this

    return object : CommutativeMonoid<A> {
        override val neutral = monoid.neutral

        override fun invoke(left: A, right: A) = monoid(left, right)

        override fun over(operands: Iterable<A>): A {
            val iterator = operands.iterator()

            return when {
                iterator.hasNext() -> iterator.reduce(this, zero)
                else -> neutral
            }
        }

        override fun over(multiset: Multiset<A>) = when (zero) {
            in multiset -> zero
            else -> super.over(multiset)
        }

        override fun repeat(times: Int): UnaryOperation<A> {
            val repeated = monoid.repeat(times)

            return UnaryOperation { operand ->
                when (operand) {
                    zero -> zero
                    else -> repeated.over(operand)
                }
            }
        }
    }
}
