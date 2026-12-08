package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.TypedUuid
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(CustomerId.Factory::class)
class CustomerId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CustomerId>(::CustomerId)
}
