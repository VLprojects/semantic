package pro.vlprojects.semantic.design.add.predicate.unary.composite

import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.describeOperand

internal class Implication<in T>(
    val antecedent: Predicate<T>,
    val consequent: Predicate<T>,
) : CompositePredicate<T>() {

    override val operands = listOf(antecedent, consequent)

    override val isCommutative = false

    override val expression get() = "${antecedent.describeOperand()} implies ${consequent.describeOperand()}"

    override fun evaluate(target: T): Boolean = when {
        antecedent.evaluate(target) -> consequent.evaluate(target)
        else -> true
    }
}
