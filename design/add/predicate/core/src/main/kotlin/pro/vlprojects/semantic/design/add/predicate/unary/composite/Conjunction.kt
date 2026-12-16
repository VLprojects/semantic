package pro.vlprojects.semantic.design.add.predicate.unary.composite

import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.describeOperand

internal class Conjunction<in T>(override val operands: List<Predicate<T>>) : CompositePredicate<T>() {
    override val expression get() = operands.joinToString(" and ", transform = Predicate<*>::describeOperand)

    override fun evaluate(target: T): Boolean = operands.all { operand -> operand.evaluate(target) }
}
