package pro.vlprojects.semantic.idiom.predicate.decorated

import pro.vlprojects.semantic.idiom.predicate.LAMBDA
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal data class NamedPredicate<in T>(
    override val name: String,
    val predicate: Predicate<T>,
) : DecoratedPredicate<T>() {

    override val expression get() = when {
        predicate.javaClass.isSynthetic -> LAMBDA
        else -> predicate.describe()
    }

    override fun evaluate(target: T): Boolean = predicate.evaluate(target)
}
