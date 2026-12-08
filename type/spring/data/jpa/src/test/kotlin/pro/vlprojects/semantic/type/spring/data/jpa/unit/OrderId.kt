package pro.vlprojects.semantic.type.spring.data.jpa.unit

import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import pro.vlprojects.semantic.type.spring.data.jpa.AbstractJpaTyped
import java.util.UUID
import jakarta.persistence.Embeddable

@Embeddable
class OrderId private constructor(value: UUID) : AbstractJpaTyped<UUID>(value) {

    companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
}
