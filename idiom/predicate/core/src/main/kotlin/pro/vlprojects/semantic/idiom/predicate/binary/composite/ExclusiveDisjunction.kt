package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describeOperand

internal class ExclusiveDisjunction<in T, in U>(
    val left: Predicate<T, U>,
    val right: Predicate<T, U>,
) : CompositePredicate<T, U>() {

    override val operands = listOf(left, right)

    override val expression get() = "${left.describeOperand()} xor ${right.describeOperand()}"

    override fun evaluate(first: T, second: U): Boolean = left.evaluate(first, second) xor right.evaluate(first, second)
}
