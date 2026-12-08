package pro.vlprojects.semantic.type.spring.data.jdbc.unit

import pro.vlprojects.semantic.type.TypedLong
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedLongFactory

@DeclaredFactory(PurchaseId.Factory::class)
class PurchaseId private constructor(value: Long) : TypedLong(value) {

    companion object Factory : TypedLongFactory<PurchaseId>(::PurchaseId)
}
