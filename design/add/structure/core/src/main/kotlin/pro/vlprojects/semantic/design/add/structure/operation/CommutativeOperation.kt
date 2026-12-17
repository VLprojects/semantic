package pro.vlprojects.semantic.design.add.structure.operation

/**
 * A binary operation with the law of commutativity, `a · b = b · a`: addition, `max`, the mean of
 * two numbers. Concatenation breaks the law.
 *
 * Alone the law speaks of a pair only: a fold still depends on the order of operands, as the mean
 * of two numbers shows. With associativity the order of all operands stops to matter; see
 * CommutativeSemigroup.
 */
public fun interface CommutativeOperation<A> : BinaryOperation<A>
