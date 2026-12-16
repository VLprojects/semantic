package pro.vlprojects.semantic.design.add.predicate.unary

import pro.vlprojects.semantic.design.add.predicate.UNNAMED

internal abstract class AbstractPredicate<in T> : Predicate<T> {

    open val name = UNNAMED

    abstract val expression: String

    abstract override fun equals(other: Any?): Boolean

    abstract override fun hashCode(): Int

    // Final, so a data class or a data object keeps the one format instead of generating its own.
    final override fun toString(): String = "$name predicate [$expression]"
}
