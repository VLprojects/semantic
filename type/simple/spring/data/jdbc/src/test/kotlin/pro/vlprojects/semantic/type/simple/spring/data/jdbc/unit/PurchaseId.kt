package pro.vlprojects.semantic.type.simple.spring.data.jdbc.unit

import pro.vlprojects.semantic.type.simple.TypedLong
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory

@DeclaredFactory(PurchaseId.Factory::class)
class PurchaseId private constructor(value: Long) : TypedLong(value) {

    companion object Factory : TypedLongFactory<PurchaseId>(::PurchaseId)
}
