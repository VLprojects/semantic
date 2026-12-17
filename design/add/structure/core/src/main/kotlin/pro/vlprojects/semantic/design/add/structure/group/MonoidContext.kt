package pro.vlprojects.semantic.design.add.structure.group

/**
 * [Monoid.neutral] of the monoid in context, as a function: a property cannot take a type parameter
 * missing from its receiver. `context(addition: Monoid<Money>)` gives `neutral()` = `Money.ZERO`.
 */
context(monoid: Monoid<A>)
public fun <A> neutral(): A = monoid.neutral
