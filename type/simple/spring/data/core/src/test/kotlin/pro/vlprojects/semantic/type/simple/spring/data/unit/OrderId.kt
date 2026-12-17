package pro.vlprojects.semantic.type.simple.spring.data.unit

import pro.vlprojects.semantic.type.simple.TypedUuid
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(OrderId.Factory::class)
class OrderId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
}
