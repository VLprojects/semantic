package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.reduceUntil

internal fun <A> BoundedSemilattice<A>.stopAt(element: A): BoundedSemilattice<A> {
    val semilattice = this

    return object : BoundedSemilattice<A> {
        override val neutral = semilattice.neutral

        override fun invoke(left: A, right: A) = semilattice(left, right)

        override fun over(operands: Iterable<A>): A {
            val iterator = operands.iterator()

            return when {
                iterator.hasNext() -> iterator.reduceUntil(stop = element, operation = this)
                else -> neutral
            }
        }
    }
}
