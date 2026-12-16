package pro.vlprojects.semantic.idiom.logic

public fun Predicate<*>.isAlways(): Boolean = this === Always

public fun Predicate<*>.isNever(): Boolean = this === Never

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = when {
    isNever() -> Never
    other.isNever() -> Never
    isAlways() -> other
    other.isAlways() -> this
    else -> Predicate { target -> evaluate(target) && other.evaluate(target) }
}

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = when {
    isAlways() -> Always
    other.isAlways() -> Always
    isNever() -> other
    other.isNever() -> this
    else -> Predicate { target -> evaluate(target) || other.evaluate(target) }
}

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = when {
    isNever() -> other
    other.isNever() -> this
    isAlways() -> other.not()
    other.isAlways() -> not()
    else -> Predicate { target -> evaluate(target) xor other.evaluate(target) }
}

public operator fun <T> Predicate<T>.not(): Predicate<T> = when {
    isAlways() -> Never
    isNever() -> Always
    else -> Predicate { target -> evaluate(target).not() }
}

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = when {
    isAlways() -> Always
    isNever() -> Never
    else -> Predicate { target -> target.let(selector).let(::evaluate) }
}
