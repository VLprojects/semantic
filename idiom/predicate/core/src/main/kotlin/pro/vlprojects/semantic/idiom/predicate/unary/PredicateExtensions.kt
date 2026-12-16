package pro.vlprojects.semantic.idiom.predicate.unary

import pro.vlprojects.semantic.idiom.predicate.unary.composite.Equivalence
import pro.vlprojects.semantic.idiom.predicate.unary.composite.ExclusiveDisjunction
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Implication
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.unary.decorated.Projection
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.unary.standard.Never
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

public fun Predicate<*>.isAlways(): Boolean = this === Always

public fun Predicate<*>.isNever(): Boolean = this === Never

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = Predicate.allOf(this, other)

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = Predicate.anyOf(this, other)

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = ExclusiveDisjunction(this, other)

public infix fun <T> Predicate<T>.implies(other: Predicate<T>): Predicate<T> = Implication(this, other)

public infix fun <T> Predicate<T>.iff(other: Predicate<T>): Predicate<T> = Equivalence(this, other)

public operator fun <T> Predicate<T>.not(): Predicate<T> = Negation(this)

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = Projection(this, selector)

public fun <T> Predicate<T>.simplify(): Predicate<T> = PredicateSimplifier.simplify(this)

public operator fun <T> Predicate<T>.provideDelegate(
    thisRef: Any?,
    property: KProperty<*>,
): ReadOnlyProperty<Any?, Predicate<T>> {
    val named = Predicate.named(property.name, this)

    return ReadOnlyProperty { _, _ -> named }
}
