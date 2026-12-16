package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate
import pro.vlprojects.semantic.idiom.predicate.binary.describeOperand

internal class ExclusiveDisjunction<in T, in U>(
    val left: Predicate<T, U>,
    val right: Predicate<T, U>,
) : CompositePredicate<T, U>() {

    override val operands = listOf(left, right)

    // Kept once for an immutable predicate; the class tells apart the connectives of the same operands.
    private val hash = 31 * ExclusiveDisjunction::class.hashCode() + operands.unorderedHashCode()

    override val expression get() = "${left.describeOperand()} xor ${right.describeOperand()}"

    override fun evaluate(first: T, second: U): Boolean = left.evaluate(first, second) xor right.evaluate(first, second)

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is ExclusiveDisjunction<*, *> -> false
        else -> operands.isEqualUnordered(other.operands)
    }

    override fun hashCode(): Int = hash
}
