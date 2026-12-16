package pro.vlprojects.semantic.idiom.predicate.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.Predicate
import pro.vlprojects.semantic.idiom.predicate.describe

internal class ExclusiveDisjunction<in T>(val left: Predicate<T>, val right: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(left, right)

    override fun evaluate(target: T): Boolean = left.evaluate(target) xor right.evaluate(target)

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is ExclusiveDisjunction<*> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = operands.unorderedHashCode()

    override fun toString(): String = "(${left.describe()} xor ${right.describe()})"
}
