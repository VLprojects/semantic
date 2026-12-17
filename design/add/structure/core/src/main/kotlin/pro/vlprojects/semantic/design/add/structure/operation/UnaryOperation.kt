package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A unary operation `f : S → S` on a set `S`, given by the type `A`. A lambda or a function reference
 * is one, and it passes wherever a function is expected.
 *
 * Examples: negation of a number, complement of a set, reciprocal of a fraction.
 *
 * ```kotlin
 * val negation = UnaryOperation<Int> { operand -> -operand }
 *
 * negation.over(3) // -3
 * ```
 */
public fun interface UnaryOperation<A> : (A) -> A {

    /** Performs the operation on [operand]. */
    public fun over(operand: A): A = invoke(operand)
}
