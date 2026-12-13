package pro.vlprojects.semantic.type.simple.unit

import pro.vlprojects.semantic.type.simple.TypedUuid
import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import java.util.UUID

class OrderId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
}
