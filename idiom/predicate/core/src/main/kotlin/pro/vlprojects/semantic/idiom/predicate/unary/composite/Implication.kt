package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal data class Implication<in T>(
    val antecedent: Predicate<T>,
    val consequent: Predicate<T>,
) : CompositePredicate<T>() {

    override val operands = listOf(antecedent, consequent)

    override val expression get() = "${antecedent.describeOperand()} implies ${consequent.describeOperand()}"

    override fun evaluate(target: T): Boolean = when {
        antecedent.evaluate(target) -> consequent.evaluate(target)
        else -> true
    }

    // The class tells an implication apart from another predicate of the same two operands.
    override fun hashCode(): Int = 31 * Implication::class.hashCode() + operands.hashCode()
}
