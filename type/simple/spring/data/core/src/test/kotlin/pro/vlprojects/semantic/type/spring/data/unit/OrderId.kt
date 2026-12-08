package pro.vlprojects.semantic.type.spring.data.unit

import pro.vlprojects.semantic.type.TypedUuid
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(OrderId.Factory::class)
class OrderId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
}
