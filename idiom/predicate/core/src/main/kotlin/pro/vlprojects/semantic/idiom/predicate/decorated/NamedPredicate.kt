package pro.vlprojects.semantic.idiom.predicate.decorated

import pro.vlprojects.semantic.idiom.predicate.Predicate

internal data class NamedPredicate<in T>(val name: String, val predicate: Predicate<T>) : DecoratedPredicate<T>() {
    override fun evaluate(target: T): Boolean = predicate.evaluate(target)

    override fun toString(): String = name
}
