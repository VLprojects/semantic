package pro.vlprojects.semantic.idiom.predicate.logic

import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal data class Negation<in T>(val operand: Predicate<T>) : LogicalPredicate<T>() {
    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()

    override fun toString(): String = "not ${operand.describe()}"
}
