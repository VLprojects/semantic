package pro.vlprojects.semantic.design.add.predicate.binary.composite

import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.describeOperand

internal class Conjunction<in T, in U>(override val operands: List<Predicate<T, U>>) : CompositePredicate<T, U>() {
    override val expression get() = operands.joinToString(" and ", transform = Predicate<*, *>::describeOperand)

    override fun evaluate(first: T, second: U): Boolean = operands.all { operand -> operand.evaluate(first, second) }
}
