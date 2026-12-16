package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public interface Monoid<A> : Semigroup<A> {
    public val neutral: A

    public companion object Factory {
        public fun <A> of(operation: BinaryOperation<A>, neutral: A): Monoid<A> = object : Monoid<A> {
            override val operation = operation
            override val neutral = neutral
        }
    }
}
