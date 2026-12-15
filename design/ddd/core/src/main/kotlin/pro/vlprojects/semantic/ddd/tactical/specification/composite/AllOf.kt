package pro.vlprojects.semantic.ddd.tactical.specification.composite

import pro.vlprojects.semantic.ddd.tactical.specification.Specification
import pro.vlprojects.semantic.helper.collection.isEqualUnordered
import pro.vlprojects.semantic.helper.collection.unorderedHashCode

public class AllOf<in T> internal constructor(
    public val specifications: List<Specification<T>>,
) : Specification<T> {

    override fun isSatisfiedBy(candidate: T): Boolean = specifications.all { it.isSatisfiedBy(candidate) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AllOf<*> -> false
        else -> specifications.isEqualUnordered(other.specifications)
    }

    override fun hashCode(): Int = specifications.unorderedHashCode()

    override fun toString(): String = specifications.joinToString(" and ", "(", ")")
}
