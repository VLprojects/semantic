package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal class ExclusiveDisjunction<in T>(val left: Predicate<T>, val right: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(left, right)

    override val expression get() = "${left.describeOperand()} xor ${right.describeOperand()}"

    override fun evaluate(target: T): Boolean = left.evaluate(target) xor right.evaluate(target)
}
