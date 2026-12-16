package pro.vlprojects.semantic.idiom.logic

public val always: Predicate<Any?> = Predicate { true }

public val never: Predicate<Any?> = Predicate { false }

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

public fun <T> allOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
    .asList()
    .let(::allOf)

public fun <T> allOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
    val copy = predicates.toList()

    return Predicate { target -> copy.all { predicate -> predicate.evaluate(target) } }
}

public fun <T> anyOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
    .asList()
    .let(::anyOf)

public fun <T> anyOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
    val copy = predicates.toList()

    return Predicate { target -> copy.any { predicate -> predicate.evaluate(target) } }
}

public fun <T> noneOf(vararg predicates: Predicate<T>): Predicate<T> = predicates
    .asList()
    .let(::noneOf)

public fun <T> noneOf(predicates: Iterable<Predicate<T>>): Predicate<T> {
    val copy = predicates.toList()

    return Predicate { target -> copy.none { predicate -> predicate.evaluate(target) } }
}
