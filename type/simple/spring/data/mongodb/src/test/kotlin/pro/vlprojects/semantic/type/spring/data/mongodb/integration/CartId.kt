package pro.vlprojects.semantic.type.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.TypedUuid
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(CartId.Factory::class)
class CartId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}
