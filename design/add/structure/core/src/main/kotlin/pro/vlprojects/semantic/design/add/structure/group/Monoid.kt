package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.AssociativeOperation

public interface Monoid<A> : Semigroup<A> {

    public val neutral: A

    override fun over(operands: Iterable<A>): A = operands.fold(neutral, this)

    public companion object Factory {
        public fun <A> of(operation: AssociativeOperation<A>, neutral: A): Monoid<A> = object : Monoid<A> {
            override val neutral = neutral

            override fun invoke(left: A, right: A) = operation(left, right)
        }
    }
}
