package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.operation.reduce

internal fun <A> Monoid<A>.withZeroElement(zero: A): Monoid<A> {
    val monoid = this

    return object : Monoid<A> {
        override val neutral = monoid.neutral

        override fun invoke(left: A, right: A) = monoid(left, right)

        override fun over(operands: Iterable<A>): A {
            val iterator = operands.iterator()

            return when {
                iterator.hasNext() -> iterator.reduce(this, zero)
                else -> neutral
            }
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
