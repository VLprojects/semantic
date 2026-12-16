package pro.vlprojects.semantic.design.add.structure.group

import pro.vlprojects.semantic.design.add.structure.operation.BinaryOperation

public interface Semigroup<A> {
    public val operation: BinaryOperation<A>

    public companion object Factory {
        public fun <A> of(operation: BinaryOperation<A>): Semigroup<A> = object : Semigroup<A> {
            override val operation = operation
        }
    }
}
