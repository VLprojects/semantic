package pro.vlprojects.semantic.idiom.logic

public abstract class PredicateFactory {

    public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
        .asList()
        .let(::allOf)

    public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates.filterNot { predicate -> predicate === Always }

        return when {
            operands.any { predicate -> predicate === Never } -> Never
            operands.isEmpty() -> Always
            operands.size == 1 -> operands.single()
            else -> Predicate { target -> operands.all { predicate -> predicate.evaluate(target) } }
        }
    }

    public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
        .asList()
        .let(::anyOf)

    public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates.filterNot { predicate -> predicate === Never }

        return when {
            operands.any { predicate -> predicate === Always } -> Always
            operands.isEmpty() -> Never
            operands.size == 1 -> operands.single()
            else -> Predicate { target -> operands.any { predicate -> predicate.evaluate(target) } }
        }
    }

    public fun <T> noneOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
        .asList()
        .let(::noneOf)

    public fun <T> noneOf(predicates: Iterable<Predicate<T>>): Predicate<T> = predicates
        .let(::anyOf)
        .not()
}
