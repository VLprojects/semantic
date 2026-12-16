package pro.vlprojects.semantic.idiom.predicate.binary

import pro.vlprojects.semantic.idiom.predicate.binary.composite.Conjunction
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Disjunction
import pro.vlprojects.semantic.idiom.predicate.binary.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never

public abstract class PredicateFactory {

    public fun <T, U> always(): Predicate<T, U> = Always

    public fun <T, U> never(): Predicate<T, U> = Never

    public fun <T, U> named(name: String, predicate: Predicate<T, U>): Predicate<T, U> = NamedPredicate(name, predicate)

    public fun <T, U> allOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::allOf)

    // O(n + k) expected time; the set drops a repeated operand and keeps the order, an absorbing never ends the pass.
    public fun <T, U> allOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> {
        val operands = mutableSetOf<Predicate<T, U>>()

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
            else -> operands.toList().let(::Conjunction)
        }
    }

    public fun <T, U> anyOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::anyOf)

    // O(n + k) expected time; the set drops a repeated operand and keeps the order, an absorbing always ends the pass.
    public fun <T, U> anyOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> {
        val operands = mutableSetOf<Predicate<T, U>>()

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
            else -> operands.toList().let(::Disjunction)
        }
    }

    public fun <T, U> noneOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::noneOf)

    public fun <T, U> noneOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> = predicates.let(::anyOf).not()
}
