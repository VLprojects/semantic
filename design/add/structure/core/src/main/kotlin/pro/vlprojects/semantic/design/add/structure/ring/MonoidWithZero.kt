package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.Monoid

internal class MonoidWithZero<A>(private val monoid: Monoid<A>, private val zero: A) : Monoid<A> {

    override val neutral = monoid.neutral

    override fun invoke(left: A, right: A) = monoid(left, right)

    override fun over(operands: Iterable<A>): A {
        val iterator = operands.iterator()
        if (!iterator.hasNext()) {
            return neutral
        }

        var result = iterator.next()
        while (result != zero && iterator.hasNext()) {
            result = invoke(result, iterator.next())
        }

        return result
    }
}
