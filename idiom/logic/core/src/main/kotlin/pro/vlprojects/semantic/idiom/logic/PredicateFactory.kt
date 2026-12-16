package pro.vlprojects.semantic.idiom.logic

public abstract class PredicateFactory {

    public fun <T> always(): Predicate<T> = Always

    public fun <T> never(): Predicate<T> = Never

    public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
        .asList()
        .let(::allOf)

    public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates.filterNot(Predicate<T>::isAlways)

        return when {
            operands.any(Predicate<T>::isNever) -> Never
            operands.isEmpty() -> Always
            operands.size == 1 -> operands.single()
            else -> Predicate { target -> operands.all { predicate -> predicate.evaluate(target) } }
        }
    }

    public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
        .asList()
        .let(::anyOf)

    public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates.filterNot(Predicate<T>::isNever)

        return when {
            operands.any(Predicate<T>::isAlways) -> Always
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
