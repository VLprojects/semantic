package pro.vlprojects.semantic.design.add.predicate.unary.decorated

import pro.vlprojects.semantic.design.add.predicate.LAMBDA
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.describe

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
