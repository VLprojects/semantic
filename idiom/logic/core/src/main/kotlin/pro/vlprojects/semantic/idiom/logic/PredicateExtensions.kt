package pro.vlprojects.semantic.idiom.logic

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = when {
    this === Never -> Never
    other === Never -> Never
    this === Always -> other
    other === Always -> this
    else -> Predicate { target -> this.evaluate(target) && other.evaluate(target) }
}

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = when {
    this === Always -> Always
    other === Always -> Always
    this === Never -> other
    other === Never -> this
    else -> Predicate { target -> this.evaluate(target) || other.evaluate(target) }
}

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = when {
    this === Never -> other
    other === Never -> this
    this === Always -> !other
    other === Always -> !this
    else -> Predicate { target -> this.evaluate(target) xor other.evaluate(target) }
}

public operator fun <T> Predicate<T>.not(): Predicate<T> = when {
    this === Always -> Never
    this === Never -> Always
    else -> Predicate { target -> !this.evaluate(target) }
}

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = when {
    this === Always -> Always

    this === Never -> Never

    else -> Predicate { target ->
        target
            .let(selector)
            .let(this::evaluate)
    }
}
