package pro.vlprojects.semantic.idiom.predicate.binary

import pro.vlprojects.semantic.idiom.predicate.binary.composite.Equivalence
import pro.vlprojects.semantic.idiom.predicate.binary.composite.ExclusiveDisjunction
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Implication
import pro.vlprojects.semantic.idiom.predicate.binary.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Always
import pro.vlprojects.semantic.idiom.predicate.binary.standard.Never
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

public fun Predicate<*, *>.isAlways(): Boolean = this === Always

public fun Predicate<*, *>.isNever(): Boolean = this === Never

public infix fun <T, U> Predicate<T, U>.and(other: Predicate<T, U>): Predicate<T, U> = Predicate.allOf(this, other)

public infix fun <T, U> Predicate<T, U>.or(other: Predicate<T, U>): Predicate<T, U> = Predicate.anyOf(this, other)

public infix fun <T, U> Predicate<T, U>.xor(other: Predicate<T, U>): Predicate<T, U> = when {
    isNever() -> other
    other.isNever() -> this
    isAlways() -> other.not()
    other.isAlways() -> not()
    this == other -> Never
    else -> ExclusiveDisjunction(this, other)
}

public infix fun <T, U> Predicate<T, U>.implies(other: Predicate<T, U>): Predicate<T, U> = when {
    isNever() -> Always
    other.isAlways() -> Always
    isAlways() -> other
    other.isNever() -> not()
    this == other -> Always
    else -> Implication(this, other)
}

public infix fun <T, U> Predicate<T, U>.iff(other: Predicate<T, U>): Predicate<T, U> = when {
    isAlways() -> other
    other.isAlways() -> this
    isNever() -> other.not()
    other.isNever() -> not()
    this == other -> Always
    else -> Equivalence(this, other)
}

public operator fun <T, U> Predicate<T, U>.not(): Predicate<T, U> = when (this) {
    Always -> Never
    Never -> Always
    is Negation -> operand
    is ExclusiveDisjunction -> Equivalence(left, right)
    is Equivalence -> ExclusiveDisjunction(left, right)
    else -> Negation(this)
}

public operator fun <T, U> Predicate<T, U>.provideDelegate(
    thisRef: Any?,
    property: KProperty<*>,
): ReadOnlyProperty<Any?, Predicate<T, U>> {
    val named = Predicate.named(property.name, this)

    return ReadOnlyProperty { _, _ -> named }
}
