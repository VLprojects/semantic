package pro.vlprojects.semantic.design.add.structure.group

public fun <A> Iterable<A>.combineAll(monoid: Monoid<A>): A = fold(monoid.neutral, monoid.operation)
