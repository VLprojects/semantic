package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.operation.reduce

internal fun <A> BoundedSemilattice<A>.withZeroElement(zero: A): BoundedSemilattice<A> {
    val semilattice = this

    return object : BoundedSemilattice<A> {
        override val neutral = semilattice.neutral

        override fun invoke(left: A, right: A) = semilattice(left, right)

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
    }
}
