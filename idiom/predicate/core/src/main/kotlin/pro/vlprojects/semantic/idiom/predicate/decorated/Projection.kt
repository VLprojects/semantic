package pro.vlprojects.semantic.idiom.predicate.decorated

import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal data class Projection<in T, R>(val predicate: Predicate<R>, val selector: (T) -> R) : DecoratedPredicate<T>() {
    override fun evaluate(target: T): Boolean = target.let(selector).let(predicate::evaluate)

    override fun toString(): String = "${predicate.describe()}(${selector.describe()})"
}
