package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describeOperand

internal data class Implication<in T, in U>(
    val antecedent: Predicate<T, U>,
    val consequent: Predicate<T, U>,
) : CompositePredicate<T, U>() {

    override val operands = listOf(antecedent, consequent)

    override val expression get() = "${antecedent.describeOperand()} implies ${consequent.describeOperand()}"

    override fun evaluate(first: T, second: U): Boolean = when {
        antecedent.evaluate(first, second) -> consequent.evaluate(first, second)
        else -> true
    }

    // The class tells an implication apart from another predicate of the same two operands.
    override fun hashCode(): Int = 31 * Implication::class.hashCode() + operands.hashCode()
}
