package pro.vlprojects.semantic.idiom.logic

public fun Predicate<*>.isAlways(): Boolean = this === Always

public fun Predicate<*>.isNever(): Boolean = this === Never

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = when {
    this.isNever() -> Never
    other.isNever() -> Never
    this.isAlways() -> other
    other.isAlways() -> this
    else -> Predicate { target -> this.evaluate(target) && other.evaluate(target) }
}

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = when {
    this.isAlways() -> Always
    other.isAlways() -> Always
    this.isNever() -> other
    other.isNever() -> this
    else -> Predicate { target -> this.evaluate(target) || other.evaluate(target) }
}

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = when {
    this.isNever() -> other
    other.isNever() -> this
    this.isAlways() -> other.not()
    other.isAlways() -> this.not()
    else -> Predicate { target -> this.evaluate(target) xor other.evaluate(target) }
}

public operator fun <T> Predicate<T>.not(): Predicate<T> = when {
    this.isAlways() -> Never
    this.isNever() -> Always
    else -> Predicate { target -> this.evaluate(target).not() }
}

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = when {
    this.isAlways() -> Always
    this.isNever() -> Never
    else -> Predicate { target -> target.let(selector).let(this::evaluate) }
}
