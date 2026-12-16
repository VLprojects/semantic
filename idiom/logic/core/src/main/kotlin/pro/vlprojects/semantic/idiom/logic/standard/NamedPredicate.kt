package pro.vlprojects.semantic.idiom.logic.standard

import pro.vlprojects.semantic.idiom.logic.Predicate

internal data class NamedPredicate<in T>(val name: String, val predicate: Predicate<T>) : StandardPredicate<T> {
    override fun evaluate(target: T): Boolean = predicate.evaluate(target)

    override fun toString(): String = name
}
