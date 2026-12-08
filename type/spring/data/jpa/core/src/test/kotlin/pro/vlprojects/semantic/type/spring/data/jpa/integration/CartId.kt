package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import pro.vlprojects.semantic.type.spring.data.jpa.AbstractJpaTyped
import java.util.UUID
import jakarta.persistence.Embeddable

@Embeddable
class CartId private constructor(value: UUID) : AbstractJpaTyped<UUID>(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}
