package pro.vlprojects.semantic.idiom.logic.standard

import pro.vlprojects.semantic.idiom.logic.Predicate

internal data class Negation<in T>(val operand: Predicate<T>) : StandardPredicate<T> {
    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()

    override fun toString(): String = "!${operand.toDescription()}"
}
