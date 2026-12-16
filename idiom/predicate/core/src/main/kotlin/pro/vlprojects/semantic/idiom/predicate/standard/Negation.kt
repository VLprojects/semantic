package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.idiom.predicate.Predicate

internal data class Negation<in T>(val operand: Predicate<T>) : StandardPredicate<T>() {
    override fun evaluate(target: T): Boolean = operand.evaluate(target).not()

    override fun toString(): String = "!${operand.toDescription()}"
}
