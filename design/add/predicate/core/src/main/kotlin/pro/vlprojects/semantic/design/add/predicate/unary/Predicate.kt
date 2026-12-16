package pro.vlprojects.semantic.design.add.predicate.unary

public fun interface Predicate<in T> : (T) -> Boolean {
    public fun evaluate(target: T): Boolean

    // Time: best O(1), average O(1), worst O(1); memory: O(1).
    override fun invoke(target: T): Boolean = evaluate(target)

    public companion object Factory : PredicateFactory()
}
