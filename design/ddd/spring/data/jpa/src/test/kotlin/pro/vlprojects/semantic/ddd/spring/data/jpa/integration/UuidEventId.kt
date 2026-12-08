package pro.vlprojects.semantic.ddd.spring.data.jpa.integration

import pro.vlprojects.semantic.ddd.tactical.event.EventId
import pro.vlprojects.semantic.type.AbstractTyped
import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import java.util.UUID

class UuidEventId private constructor(
    value: UUID,
) : AbstractTyped<UUID>(value),
    EventId {

    companion object Factory : TypedUuidFactory<UuidEventId>(::UuidEventId) {

        fun new() = UUID
            .randomUUID()
            .let(::of)
    }
}
