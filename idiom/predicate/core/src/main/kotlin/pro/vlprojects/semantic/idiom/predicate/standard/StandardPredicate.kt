package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.idiom.predicate.Predicate

internal sealed class StandardPredicate<in T> : Predicate<T> {

    abstract override fun equals(other: Any?): Boolean

    abstract override fun hashCode(): Int

    abstract override fun toString(): String
}
