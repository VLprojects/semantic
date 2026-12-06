package pro.vlprojects.semantic.ddd.tactical.specification.composite

import pro.vlprojects.semantic.ddd.support.hasSameElementsAs
import pro.vlprojects.semantic.ddd.support.unorderedHashCode
import pro.vlprojects.semantic.ddd.tactical.specification.Specification

public class AllOf<in T> internal constructor(
    public val specifications: List<Specification<T>>,
) : Specification<T> {

    override fun isSatisfiedBy(candidate: T): Boolean = specifications.all { it.isSatisfiedBy(candidate) }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AllOf<*> -> false
        else -> specifications.hasSameElementsAs(other.specifications)
    }

    override fun hashCode(): Int = specifications.unorderedHashCode()

    override fun toString(): String = specifications.joinToString(" and ", "(", ")")
}
