package pro.vlprojects.semantic.idiom.predicate.unary

import pro.vlprojects.semantic.idiom.predicate.unary.composite.Conjunction
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Disjunction
import pro.vlprojects.semantic.idiom.predicate.unary.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Equality
import pro.vlprojects.semantic.idiom.predicate.unary.standard.InstanceOf
import pro.vlprojects.semantic.idiom.predicate.unary.standard.IsNotNull
import pro.vlprojects.semantic.idiom.predicate.unary.standard.IsNull
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Membership
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Never
import pro.vlprojects.semantic.idiom.predicate.unary.standard.SubtypeOf
import kotlin.reflect.KClass

public abstract class PredicateFactory {

    public fun <T> always(): Predicate<T> = Always

    public fun <T> never(): Predicate<T> = Never

    public fun nullValue(): Predicate<Any?> = IsNull

    public fun notNullValue(): Predicate<Any?> = IsNotNull

    public fun <T> equalTo(value: T): Predicate<T> = when (value) {
        null -> IsNull
        else -> Equality(value)
    }

    public fun <T> oneOf(vararg values: T): Predicate<T> = values.asList().let(::oneOf)

    public fun <T> oneOf(values: Iterable<T>): Predicate<T> {
        val distinct = values.toSet()

        return when (distinct.size) {
            0 -> Never
            1 -> distinct.single().let(::equalTo)
            else -> Membership(distinct)
        }
    }

    public fun instanceOf(type: KClass<*>): Predicate<Any?> = InstanceOf(type)

    public inline fun <reified R : Any> instanceOf(): Predicate<Any?> = instanceOf(R::class)

    public fun subtypeOf(type: KClass<*>): Predicate<KClass<*>> = SubtypeOf(type)

    public inline fun <reified R : Any> subtypeOf(): Predicate<KClass<*>> = subtypeOf(R::class)

    public fun <T> named(name: String, predicate: Predicate<T>): Predicate<T> = NamedPredicate(name, predicate)

    public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::allOf)

    // O(n + k) expected time; the set drops a repeated operand and keeps the order, an absorbing never ends the pass.
    public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = mutableSetOf<Predicate<T>>()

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

    public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::anyOf)

    // O(n + k) expected time; the set drops a repeated operand and keeps the order, an absorbing always ends the pass.
    public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
        val operands = mutableSetOf<Predicate<T>>()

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

    public fun <T> noneOf(vararg predicates: Predicate<T>): Predicate<T> = predicates.asList().let(::noneOf)

    public fun <T> noneOf(predicates: Iterable<Predicate<T>>): Predicate<T> = predicates.let(::anyOf).not()
}
