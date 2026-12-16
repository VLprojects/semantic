package pro.vlprojects.semantic.idiom.predicate

import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.Conjunction
import pro.vlprojects.semantic.idiom.predicate.standard.Disjunction
import pro.vlprojects.semantic.idiom.predicate.standard.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.standard.Never

public abstract class PredicateFactory {

    public fun <T> always(): Predicate<T> = Always

    public fun <T> never(): Predicate<T> = Never

    public fun <T> named(name: String, predicate: Predicate<T>): Predicate<T> = NamedPredicate(name, predicate)

    public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::allOf)

    public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates
            .flatMap { predicate -> predicate.toConjunctionOperands() }
            .filterNot(Predicate<T>::isAlways)

        return when {
            operands.any(Predicate<T>::isNever) -> Never
            operands.isEmpty() -> Always
            operands.size == 1 -> operands.single()
            else -> Conjunction(operands)
        }
    }

    public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::anyOf)

    public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = predicates
            .flatMap { predicate -> predicate.toDisjunctionOperands() }
            .filterNot(Predicate<T>::isNever)

        return when {
            operands.any(Predicate<T>::isAlways) -> Always
            operands.isEmpty() -> Never
            operands.size == 1 -> operands.single()
            else -> Disjunction(operands)
        }
    }

    public fun <T> noneOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::noneOf)

    public fun <T> noneOf(predicates: Iterable<Predicate<T>>): Predicate<T> = predicates.let(::anyOf).not()

    private fun <T> Predicate<T>.toConjunctionOperands(): List<Predicate<T>> = when (this) {
        is Conjunction -> operands
        else -> listOf(this)
    }

    private fun <T> Predicate<T>.toDisjunctionOperands(): List<Predicate<T>> = when (this) {
        is Disjunction -> operands
        else -> listOf(this)
    }
}
