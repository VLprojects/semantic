package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describeOperand

internal class Conjunction<in T, in U>(override val operands: List<Predicate<T, U>>) : CompositePredicate<T, U>() {

    // Kept once for an immutable predicate; the class tells apart the connectives of the same operands.
    private val hash = 31 * Conjunction::class.hashCode() + operands.unorderedHashCode()

    override val expression get() = operands.joinToString(" and ", transform = Predicate<*, *>::describeOperand)

    override fun evaluate(first: T, second: U): Boolean = operands.all { operand -> operand.evaluate(first, second) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is Conjunction<*, *> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = hash
}
