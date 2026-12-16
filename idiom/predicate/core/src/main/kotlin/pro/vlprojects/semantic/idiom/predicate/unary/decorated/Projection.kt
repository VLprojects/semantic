package pro.vlprojects.semantic.idiom.predicate.unary.decorated

import pro.vlprojects.semantic.idiom.predicate.describe
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describe
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal data class Projection<in T, R>(
    val predicate: Predicate<R>,
    val selector: (T) -> R,
) : DecoratedPredicate<T>() {

    override val expression get() = "${selector.describe()} ${predicate.describeOperand()}"

    override fun evaluate(target: T): Boolean = target.let(selector).let(predicate::evaluate)
}
