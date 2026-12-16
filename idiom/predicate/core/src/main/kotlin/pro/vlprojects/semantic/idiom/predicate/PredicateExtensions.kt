package pro.vlprojects.semantic.idiom.predicate

import pro.vlprojects.semantic.idiom.predicate.composite.ExclusiveDisjunction
import pro.vlprojects.semantic.idiom.predicate.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.decorated.Projection
import pro.vlprojects.semantic.idiom.predicate.standard.Always
import pro.vlprojects.semantic.idiom.predicate.standard.IsNotNull
import pro.vlprojects.semantic.idiom.predicate.standard.IsNull
import pro.vlprojects.semantic.idiom.predicate.standard.Never
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

public fun Predicate<*>.isAlways(): Boolean = this === Always

public fun Predicate<*>.isNever(): Boolean = this === Never

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = Predicate.allOf(this, other)

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = Predicate.anyOf(this, other)

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = when {
    isNever() -> other
    other.isNever() -> this
    isAlways() -> other.not()
    other.isAlways() -> not()
    else -> ExclusiveDisjunction(this, other)
}

public operator fun <T> Predicate<T>.not(): Predicate<T> = when (this) {
    Always -> Never
    Never -> Always
    IsNull -> IsNotNull
    IsNotNull -> IsNull
    is Negation -> operand
    else -> Negation(this)
}

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = when {
    isAlways() -> Always
    isNever() -> Never
    else -> Projection(this, selector)
}

public operator fun <T> Predicate<T>.provideDelegate(
    thisRef: Any?,
    property: KProperty<*>,
): ReadOnlyProperty<Any?, Predicate<T>> {
    val named = Predicate.named(property.name, this)

    return ReadOnlyProperty { _, _ -> named }
}
