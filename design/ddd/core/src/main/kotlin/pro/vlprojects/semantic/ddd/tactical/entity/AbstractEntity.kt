package pro.vlprojects.semantic.ddd.tactical.entity

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.format.abbreviation.abbreviated

public abstract class AbstractEntity<E : Entity<E, I>, I : Identifier> : Entity<E, I> {

    // Open, so that the base of a store maps them and a lazy proxy answers with its own key, not an empty field.
    override lateinit var identifier: I
        protected set

    override var version: Long = 0
        protected set

    protected fun assignVersion(version: Long) {
        this.version = version
    }

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other == null -> false
        this::class != other::class -> false
        else -> identifier == (other as Entity<*, *>).identifier
    }

    override fun hashCode(): Int = identifier.hashCode()

    override fun toString(): String = "${this::class.simpleName} [entity][id: ${identifier.toString().abbreviated()}]"
}
