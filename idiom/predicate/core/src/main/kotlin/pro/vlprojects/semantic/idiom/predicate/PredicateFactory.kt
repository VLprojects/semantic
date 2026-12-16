package pro.vlprojects.semantic.idiom.predicate

import pro.vlprojects.semantic.idiom.predicate.composite.Conjunction
import pro.vlprojects.semantic.idiom.predicate.composite.Disjunction
import pro.vlprojects.semantic.idiom.predicate.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.Never

public abstract class PredicateFactory {

    public fun <T> always(): Predicate<T> = Always

    public fun <T> never(): Predicate<T> = Never

    public fun <T> named(name: String, predicate: Predicate<T>): Predicate<T> = NamedPredicate(name, predicate)

    public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::allOf)

    // O(n + k) time, one list of k operands; an absorbing never ends the pass at once.
    public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = mutableListOf<Predicate<T>>()

        for (predicate in predicates) {
            when (predicate) {
                Never -> return Never
                Always -> Unit
                is Conjunction -> operands.addAll(predicate.operands)
                else -> operands.add(predicate)
            }
        }

        return when (operands.size) {
            0 -> Always
            1 -> operands.single()
            else -> Conjunction(operands)
        }
    }

    public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::anyOf)

    // O(n + k) time, one list of k operands; an absorbing always ends the pass at once.
    public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = mutableListOf<Predicate<T>>()

        for (predicate in predicates) {
            when (predicate) {
                Always -> return Always
                Never -> Unit
                is Disjunction -> operands.addAll(predicate.operands)
                else -> operands.add(predicate)
            }
        }

        return when (operands.size) {
            0 -> Never
            1 -> operands.single()
            else -> Disjunction(operands)
        }
    }

    public fun <T> noneOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::noneOf)

    public fun <T> noneOf(predicates: Iterable<Predicate<T>>): Predicate<T> = predicates.let(::anyOf).not()
}
