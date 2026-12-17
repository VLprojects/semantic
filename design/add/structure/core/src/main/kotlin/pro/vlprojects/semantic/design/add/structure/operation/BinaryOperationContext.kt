package pro.vlprojects.semantic.design.add.structure.operation

/**
 * [BinaryOperation.over] of the operation in context, with no name of it:
 * `context(addition: Monoid<Money>) fun Order.total() = over(subtotal, shipping)`.
 */
context(operation: BinaryOperation<A>)
public fun <A> over(left: A, right: A): A = operation.over(left, right)

/** [BinaryOperation.over] of the operation in context: `over(createdAt, paidAt, shippedAt)` gives the latest. */
context(operation: BinaryOperation<A>)
public fun <A> over(vararg operands: A): A = operation.over(*operands)

/** [BinaryOperation.over] of the operation in context: `over(cart.map(CartItem::cost))` gives the total. */
context(operation: BinaryOperation<A>)
public fun <A> over(operands: Iterable<A>): A = operation.over(operands)
