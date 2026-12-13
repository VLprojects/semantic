package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.simple.TypedUuid
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import java.util.UUID

@DeclaredFactory(CustomerId.Factory::class)
class CustomerId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CustomerId>(::CustomerId)
}
