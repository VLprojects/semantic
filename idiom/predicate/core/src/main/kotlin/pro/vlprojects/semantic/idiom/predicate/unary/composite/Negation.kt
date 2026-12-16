package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal data class Negation<in T>(val operand: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(operand)

    override val expression get() = "not ${operand.describeOperand()}"

    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()

    // The class tells a negation apart from its operand, whose hash a data class would take as is.
    override fun hashCode(): Int = 31 * Negation::class.hashCode() + operand.hashCode()
}
