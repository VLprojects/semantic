package pro.vlprojects.semantic.type

public abstract class AbstractTyped<out V : Any>(override val value: V) : Typed<V> {

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is AbstractTyped<*> -> false
        this::class != other::class -> false
        else -> this.value == other.value
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = this.value.toString()
}
