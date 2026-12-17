package pro.vlprojects.semantic.type.simple.spring.data.jpa

import pro.vlprojects.semantic.type.simple.Typed
import java.io.Serializable
import jakarta.persistence.MappedSuperclass

// Not AbstractTyped: JPA builds an embeddable by a constructor with no arguments, and kotlin-jpa writes one
// into a subclass only when its superclass has one.
@TypedColumn
@MappedSuperclass
public abstract class AbstractJpaTyped<out V : Any>(override val value: V) : Typed<V>, Serializable {

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AbstractJpaTyped<*> -> false
        this::class != other::class -> false
        else -> this.value == other.value
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = this.value.toString()
}
