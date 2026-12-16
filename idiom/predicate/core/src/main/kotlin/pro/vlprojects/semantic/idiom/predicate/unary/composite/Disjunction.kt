package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal class Disjunction<in T>(override val operands: List<Predicate<T>>) : CompositePredicate<T>() {
    override val expression get() = operands.joinToString(" or ", transform = Predicate<*>::describeOperand)

    override fun evaluate(target: T): Boolean = operands.any { operand -> operand.evaluate(target) }
}
