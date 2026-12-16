package pro.vlprojects.semantic.design.add.predicate.binary

public fun interface Predicate<in T, in U> : (T, U) -> Boolean {
    public fun evaluate(first: T, second: U): Boolean

    override fun invoke(first: T, second: U): Boolean = evaluate(first, second)

    public companion object Factory : PredicateFactory()
}
