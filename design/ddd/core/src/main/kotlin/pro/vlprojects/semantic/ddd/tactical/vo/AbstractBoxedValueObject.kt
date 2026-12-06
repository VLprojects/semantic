package pro.vlprojects.semantic.ddd.tactical.vo

public abstract class AbstractBoxedValueObject<out T : Any>(
    override val value: T,
) : BoxedValueObject<T> {

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other == null -> false
        this::class != other::class -> false
        else -> value == (other as AbstractBoxedValueObject<*>).value
    }

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value.toString()
}
