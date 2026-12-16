package pro.vlprojects.semantic.idiom.predicate.binary.decorated

import pro.vlprojects.semantic.idiom.predicate.LAMBDA
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describe

internal data class NamedPredicate<in T, in U>(
    override val name: String,
    val predicate: Predicate<T, U>,
) : DecoratedPredicate<T, U>() {

    override val expression get() = when {
        predicate.javaClass.isSynthetic -> LAMBDA
        else -> predicate.describe()
    }

    override fun evaluate(first: T, second: U): Boolean = predicate.evaluate(first, second)
}
