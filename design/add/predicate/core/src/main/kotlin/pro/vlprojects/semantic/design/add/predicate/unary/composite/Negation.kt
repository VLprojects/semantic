package pro.vlprojects.semantic.design.add.predicate.unary.composite

import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.describeOperand

internal class Negation<in T>(val operand: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(operand)

    override val expression get() = "not ${operand.describeOperand()}"

    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()
}
