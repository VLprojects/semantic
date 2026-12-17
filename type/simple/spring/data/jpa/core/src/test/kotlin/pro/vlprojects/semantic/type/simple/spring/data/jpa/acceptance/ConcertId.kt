package pro.vlprojects.semantic.type.simple.spring.data.jpa.acceptance

import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import java.util.UUID
import jakarta.persistence.Embeddable

@Embeddable
class ConcertId private constructor(value: UUID) : AbstractJpaTyped<UUID>(value) {

    companion object Factory : TypedUuidFactory<ConcertId>(::ConcertId)
}
