package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.idiom.predicate.Predicate

internal data class Projection<in T, R>(val predicate: Predicate<R>, val selector: (T) -> R) : StandardPredicate<T>() {
    override fun evaluate(target: T): Boolean = target.let(selector).let(predicate::evaluate)

    override fun toString(): String = "${predicate.toDescription()}(${selector.toDescription()})"
}
