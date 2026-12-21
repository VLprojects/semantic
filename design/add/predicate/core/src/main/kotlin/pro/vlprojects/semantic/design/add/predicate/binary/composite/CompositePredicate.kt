package pro.vlprojects.semantic.design.add.predicate.binary.composite

import pro.vlprojects.semantic.collection.helper.isEqualUnordered
import pro.vlprojects.semantic.collection.helper.unorderedHashCode
import pro.vlprojects.semantic.design.add.predicate.binary.AbstractPredicate
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate

internal sealed class CompositePredicate<in T, in U> : AbstractPredicate<T, U>() {

    abstract val operands: List<Predicate<T, U>>

    open val isCommutative = true

    // Kept once for an immutable predicate, as String keeps its hash: racing threads only compute it twice.
    private var hash = 0

    final override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is CompositePredicate<*, *> -> false
        other.javaClass != javaClass -> false
        hashCode() != other.hashCode() -> false
        isCommutative -> operands.isEqualUnordered(other.operands)
        else -> operands == other.operands
    }

    final override fun hashCode(): Int = when (hash) {
        0 -> computeHash().also { computed -> hash = computed }
        else -> hash
    }

    // The class tells apart the connectives of the same operands.
    private fun computeHash() = 31 * javaClass.hashCode() + hashOperands()

    private fun hashOperands() = when {
        isCommutative -> operands.unorderedHashCode()
        else -> operands.hashCode()
    }
}
