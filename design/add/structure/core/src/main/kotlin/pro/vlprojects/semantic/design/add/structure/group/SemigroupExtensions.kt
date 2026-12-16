package pro.vlprojects.semantic.design.add.structure.group

public fun <A> Iterable<A>.combineAllOrNull(semigroup: Semigroup<A>): A? = reduceOrNull(semigroup.operation)
