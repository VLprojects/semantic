package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A unary operation on a set `S` is a map `f : S → S`. The set is given by the type `A`; a lambda or a
 * function reference is a unary operation and passes wherever a function is expected.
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

    /** One operation: `f(operand)`. */
    public fun over(operand: A): A = invoke(operand)
}
