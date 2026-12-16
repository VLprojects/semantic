package pro.vlprojects.semantic.idiom.predicate.decorated

import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe
import pro.vlprojects.semantic.idiom.predicate.describeOperand

internal data class Projection<in T, R>(
    val predicate: Predicate<R>,
    val selector: (T) -> R,
) : DecoratedPredicate<T>() {

    override val expression get() = "${predicate.describeOperand()} on ${selector.describe()}"

    override fun evaluate(target: T): Boolean = target.let(selector).let(predicate::evaluate)
}
