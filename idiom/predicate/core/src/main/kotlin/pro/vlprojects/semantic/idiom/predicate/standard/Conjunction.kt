package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.Predicate

internal class Conjunction<in T>(val operands: List<Predicate<T>>) : StandardPredicate<T>() {

    override fun evaluate(target: T): Boolean = operands.all { operand -> operand.evaluate(target) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is Conjunction<*> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = operands.unorderedHashCode()

    override fun toString(): String = operands.joinToString(" and ", "(", ")", transform = Predicate<*>::toDescription)
}
