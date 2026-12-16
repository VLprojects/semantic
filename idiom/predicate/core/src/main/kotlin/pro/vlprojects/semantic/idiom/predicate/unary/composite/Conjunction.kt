package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal class Conjunction<in T>(override val operands: List<Predicate<T>>) : CompositePredicate<T>() {

    // Kept once for an immutable predicate; the class tells apart the connectives of the same operands.
    private val hash = 31 * Conjunction::class.hashCode() + operands.unorderedHashCode()

    override val expression get() = operands.joinToString(" and ", transform = Predicate<*>::describeOperand)

    override fun evaluate(target: T): Boolean = operands.all { operand -> operand.evaluate(target) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is Conjunction<*> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = hash
}
