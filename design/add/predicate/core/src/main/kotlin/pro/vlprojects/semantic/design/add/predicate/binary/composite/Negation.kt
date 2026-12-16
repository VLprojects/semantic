package pro.vlprojects.semantic.design.add.predicate.binary.composite

import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.describeOperand

internal class Negation<in T, in U>(val operand: Predicate<T, U>) : CompositePredicate<T, U>() {

    override val operands = listOf(operand)

    override val expression get() = "not ${operand.describeOperand()}"

    override fun evaluate(first: T, second: U): Boolean = operand.evaluate(first, second).not()
}
