package pro.vlprojects.semantic.idiom.logic

public fun interface Predicate<in T> {

    public fun evaluate(target: T): Boolean

    public companion object Factory {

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
    }
}
