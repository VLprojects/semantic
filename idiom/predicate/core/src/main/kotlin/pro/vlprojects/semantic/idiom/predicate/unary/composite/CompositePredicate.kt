package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode
import pro.vlprojects.semantic.idiom.predicate.unary.AbstractPredicate
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate

internal sealed class CompositePredicate<in T> : AbstractPredicate<T>() {

    abstract val operands: List<Predicate<T>>

    open val isCommutative = true

    // Kept once for an immutable predicate; the class tells apart the connectives of the same operands.
    private val hash by lazy(LazyThreadSafetyMode.PUBLICATION) { 31 * javaClass.hashCode() + hashOperands() }

    final override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is CompositePredicate<*> -> false
        other.javaClass != javaClass -> false
        isCommutative -> operands.isEqualUnordered(other.operands)
        else -> operands == other.operands
    }

    final override fun hashCode(): Int = hash

    private fun hashOperands() = when {
        isCommutative -> operands.unorderedHashCode()
        else -> operands.hashCode()
    }
}
