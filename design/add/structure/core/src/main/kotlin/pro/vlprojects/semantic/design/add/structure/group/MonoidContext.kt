package pro.vlprojects.semantic.design.add.structure.group

/**
 * [Monoid.neutral] of the monoid in context. A function, not a property: Kotlin does not allow a property
 * a type parameter missing from its receiver.
 *
 * Examples:
 *
 * ```kotlin
 * val moneyAddition = Monoid.of(operation = Money::plus, neutral = Money.ZERO)
 *
 * context(addition: Monoid<Money>)
 * fun Order.total(giftWrapping: Money?) = over(subtotal, shipping, giftWrapping ?: neutral())
 *
 * with(moneyAddition) { order.total(giftWrapping = null) } // subtotal + shipping + Money.ZERO
 * ```
 */
context(monoid: Monoid<A>)
public fun <A> neutral(): A = monoid.neutral
