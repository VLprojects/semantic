package pro.vlprojects.semantic.type

import java.io.Serializable

// Serializable here: a serializable subclass would not write the value of a superclass that is not.
public abstract class AbstractTyped<out V : Serializable>(
    override val value: V,
) : Typed<V>,
    Serializable {

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AbstractTyped<*> -> false
        this::class != other::class -> false
        else -> this.value == other.value
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = this.value.toString()
}
