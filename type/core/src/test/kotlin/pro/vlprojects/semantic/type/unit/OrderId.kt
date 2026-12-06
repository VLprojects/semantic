package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.TypedUuid
import pro.vlprojects.semantic.type.TypedUuidFactory
import java.util.UUID

class OrderId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<OrderId>(::OrderId)
}
