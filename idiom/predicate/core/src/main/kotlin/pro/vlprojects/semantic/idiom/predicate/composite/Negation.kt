package pro.vlprojects.semantic.idiom.predicate.composite

import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describeOperand

internal data class Negation<in T>(val operand: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(operand)

    override val expression get() = "not ${operand.describeOperand()}"

    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()
}
