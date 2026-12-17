package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.reduceUntil

internal fun <A> Monoid<A>.stopAt(element: A): Monoid<A> {
    val monoid = this

    return object : Monoid<A> {
        override val neutral = monoid.neutral

        override fun invoke(left: A, right: A) = monoid(left, right)

        override fun over(operands: Iterable<A>): A {
            val iterator = operands.iterator()

            return when {
                iterator.hasNext() -> iterator.reduceUntil(stop = element, operation = this)
                else -> neutral
            }
        }
    }
}
