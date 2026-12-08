package pro.vlprojects.semantic.ddd.tactical.event

import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import java.util.UUID

public class EventId private constructor(
    public val value: UUID,
) : Identifier {

    override fun equals(other: Any?): Boolean = when {
        this === other -> true
        other !is EventId -> false
        else -> this.value == other.value
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = this.value.toString()

    public companion object Factory {

        public fun of(value: UUID): EventId = EventId(value)

        public fun new(): EventId = UUID
            .randomUUID()
            .let(::EventId)
    }
}
