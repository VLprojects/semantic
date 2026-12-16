package pro.vlprojects.semantic.idiom.predicate.unary

public fun interface Predicate<in T> {
    public fun evaluate(target: T): Boolean

    public companion object Factory : PredicateFactory()
}
