package pro.vlprojects.semantic.idiom.predicate.composite

import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal data class Negation<in T>(val operand: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(operand)

    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()

    override fun toString(): String = "not ${operand.describe()}"
}
