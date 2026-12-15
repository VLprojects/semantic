package pro.vlprojects.semantic.ddd.tactical.specification.composite

import pro.vlprojects.semantic.ddd.tactical.specification.Specification
import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode

public class AnyOf<in T> internal constructor(
    public val specifications: List<Specification<T>>,
) : Specification<T> {

    override fun isSatisfiedBy(candidate: T): Boolean = specifications.any { it.isSatisfiedBy(candidate) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AnyOf<*> -> false
        else -> specifications.isEqualUnordered(other.specifications)
    }

    override fun hashCode(): Int = specifications.unorderedHashCode()

    override fun toString(): String = specifications.joinToString(" or ", "(", ")")
}
