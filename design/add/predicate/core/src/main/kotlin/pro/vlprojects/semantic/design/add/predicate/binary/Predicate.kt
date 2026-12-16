package pro.vlprojects.semantic.design.add.predicate.binary

public fun interface Predicate<in T, in U> {
    public fun evaluate(first: T, second: U): Boolean

    public companion object Factory : PredicateFactory()
}
