package pro.vlprojects.semantic.design.add.predicate.unary

public fun interface Predicate<in T> : (T) -> Boolean {
    public fun evaluate(target: T): Boolean

    override fun invoke(target: T): Boolean = evaluate(target)

    public companion object Factory : PredicateFactory()
}
