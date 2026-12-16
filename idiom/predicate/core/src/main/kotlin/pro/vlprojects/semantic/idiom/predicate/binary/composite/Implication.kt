package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describeOperand

internal class Implication<in T, in U>(
    val antecedent: Predicate<T, U>,
    val consequent: Predicate<T, U>,
) : CompositePredicate<T, U>() {

    override val operands = listOf(antecedent, consequent)

    override val isCommutative = false

    override val expression get() = "${antecedent.describeOperand()} implies ${consequent.describeOperand()}"

    override fun evaluate(first: T, second: U): Boolean = when {
        antecedent.evaluate(first, second) -> consequent.evaluate(first, second)
        else -> true
    }
}
