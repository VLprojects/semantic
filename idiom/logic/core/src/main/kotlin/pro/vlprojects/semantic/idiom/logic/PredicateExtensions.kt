package pro.vlprojects.semantic.idiom.logic

public infix fun <T> Predicate<T>.and(other: Predicate<T>): Predicate<T> = Predicate { target ->
    this.evaluate(target) && other.evaluate(target)
}

public infix fun <T> Predicate<T>.or(other: Predicate<T>): Predicate<T> = Predicate { target ->
    this.evaluate(target) || other.evaluate(target)
}

public infix fun <T> Predicate<T>.xor(other: Predicate<T>): Predicate<T> = Predicate { target ->
    this.evaluate(target) xor other.evaluate(target)
}

public operator fun <T> Predicate<T>.not(): Predicate<T> = Predicate { target -> !this.evaluate(target) }

public fun <T, R> Predicate<R>.on(selector: (T) -> R): Predicate<T> = Predicate { target ->
    target
        .let(selector)
        .let(this::evaluate)
}
