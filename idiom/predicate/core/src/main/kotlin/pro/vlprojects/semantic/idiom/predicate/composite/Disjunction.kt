package pro.vlprojects.semantic.idiom.predicate.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal class Disjunction<in T>(override val operands: List<Predicate<T>>) : CompositePredicate<T>() {

    // An immutable predicate keeps its hash, so a nested one is not walked again on every call.
    private val hash = operands.unorderedHashCode()

    override fun evaluate(target: T): Boolean = operands.any { operand -> operand.evaluate(target) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is Disjunction<*> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = hash

    override fun toString(): String = operands.joinToString(" or ", "(", ")", transform = Predicate<*>::describe)
}
