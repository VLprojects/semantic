package pro.vlprojects.semantic.idiom.logic

public fun interface Predicate<in T> {

    public fun evaluate(target: T): Boolean

    public companion object Factory : PredicateFactory()
}
