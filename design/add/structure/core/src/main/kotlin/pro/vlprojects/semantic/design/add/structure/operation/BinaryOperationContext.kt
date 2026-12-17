package pro.vlprojects.semantic.design.add.structure.operation

/**
 * [BinaryOperation.over] of the operation in context: `left · right`. The operation is not named in the
 * call; it comes from `with`, a `context` block or a context parameter of the caller.
 *
 * Examples:
 *
 * ```kotlin
 * val moneyAddition = Monoid.of(operation = Money::plus, neutral = Money.ZERO)
 *
 * context(addition: Monoid<Money>)
 * fun Order.total() = over(subtotal, shipping) // instead of addition.over(subtotal, shipping)
 *
 * with(moneyAddition) { order.total() } // subtotal + shipping
 * ```
 */
context(operation: BinaryOperation<A>)
public fun <A> over(left: A, right: A): A = operation.over(left, right)

/**
 * [BinaryOperation.over] of the operation in context: its operands listed in the call, from left to right.
 *
 * Examples:
 *
 * ```kotlin
 * val latest = CommutativeSemigroup<Instant>(::maxOf)
 *
 * context(latest: Semigroup<Instant>)
 * fun Order.updatedAt() = over(createdAt, paidAt, shippedAt)
 *
 * with(latest) { order.updatedAt() } // the latest of the three
 * ```
 */
context(operation: BinaryOperation<A>)
public fun <A> over(vararg operands: A): A = operation.over(*operands)

/**
 * [BinaryOperation.over] of the operation in context: the operands of a collection, from left to right.
 * A monoid in context gives its neutral element for an empty collection, any other operation rejects it.
 *
 * Examples:
 *
 * ```kotlin
 * context(addition: Monoid<Money>)
 * fun Cart.total() = over(items.map(CartItem::cost))
 *
 * with(moneyAddition) { cart.total() } // the sum of the costs, Money.ZERO for an empty cart
 * ```
 */
context(operation: BinaryOperation<A>)
public fun <A> over(operands: Iterable<A>): A = operation.over(operands)
