package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.AbstractTyped
import pro.vlprojects.semantic.type.TypedFactory
import java.util.UUID

class CartId private constructor(value: UUID) : AbstractTyped<UUID>(value) {

    companion object Factory : TypedFactory<CartId, UUID>(::CartId, UUID::fromString)
}
