package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.simple.TypedUuid
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(CartId.Factory::class)
class CartId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}
