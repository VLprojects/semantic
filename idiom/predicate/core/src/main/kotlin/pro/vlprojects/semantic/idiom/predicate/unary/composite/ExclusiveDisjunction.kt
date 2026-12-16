package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate
import pro.vlprojects.semantic.idiom.predicate.unary.describeOperand

internal class ExclusiveDisjunction<in T>(val left: Predicate<T>, val right: Predicate<T>) : CompositePredicate<T>() {

    override val operands = listOf(left, right)

    // Kept once for an immutable predicate; the class tells apart the connectives of the same operands.
    private val hash = 31 * ExclusiveDisjunction::class.hashCode() + operands.unorderedHashCode()

    override val expression get() = "${left.describeOperand()} xor ${right.describeOperand()}"

    override fun evaluate(target: T): Boolean = left.evaluate(target) xor right.evaluate(target)

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is ExclusiveDisjunction<*> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = hash
}
