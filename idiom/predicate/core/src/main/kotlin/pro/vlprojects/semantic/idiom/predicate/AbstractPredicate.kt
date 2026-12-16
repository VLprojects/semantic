package pro.vlprojects.semantic.idiom.predicate

internal abstract class AbstractPredicate<in T> : Predicate<T> {

    abstract override fun equals(other: Any?): Boolean

    abstract override fun hashCode(): Int

    abstract override fun toString(): String
}
