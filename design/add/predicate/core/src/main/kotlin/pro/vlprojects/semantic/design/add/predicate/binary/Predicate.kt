package pro.vlprojects.semantic.design.add.predicate.binary

public fun interface Predicate<in T, in U> : (T, U) -> Boolean {
    public fun evaluate(first: T, second: U): Boolean

    // Time: best O(1), average O(1), worst O(1); memory: O(1).
    override fun invoke(first: T, second: U): Boolean = evaluate(first, second)

    public companion object Factory : PredicateFactory()
}
