package pro.vlprojects.semantic.design.add.predicate.binary

import pro.vlprojects.semantic.design.add.predicate.binary.composite.Conjunction
import pro.vlprojects.semantic.design.add.predicate.binary.composite.Disjunction
import pro.vlprojects.semantic.design.add.predicate.binary.decorated.NamedPredicate
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Always
import pro.vlprojects.semantic.design.add.predicate.binary.standard.Never

/**
 * - k: operands once a nested join unfolds into its own
 */
public abstract class PredicateFactory {

    public fun <T, U> always(): Predicate<T, U> = Always

    public fun <T, U> never(): Predicate<T, U> = Never

    public fun <T, U> named(name: String, predicate: Predicate<T, U>): Predicate<T, U> = NamedPredicate(name, predicate)

    public fun <T, U> allOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::allOf)

    // Time: best O(k), average O(k), worst O(k); memory: O(k).
    public fun <T, U> allOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> {
        val operands = mutableListOf<Predicate<T, U>>()

        for (predicate in predicates) {
            when (predicate) {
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

    public fun <T, U> anyOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::anyOf)

    // Time: best O(k), average O(k), worst O(k); memory: O(k).
    public fun <T, U> anyOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> {
        val operands = mutableListOf<Predicate<T, U>>()

        for (predicate in predicates) {
            when (predicate) {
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

    public fun <T, U> noneOf(vararg predicates: Predicate<T, U>): Predicate<T, U> = predicates.asList().let(::noneOf)

    public fun <T, U> noneOf(predicates: Iterable<Predicate<T, U>>): Predicate<T, U> = predicates.let(::anyOf).not()
}
