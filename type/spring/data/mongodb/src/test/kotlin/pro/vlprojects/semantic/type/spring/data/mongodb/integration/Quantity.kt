package pro.vlprojects.semantic.type.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.TypedInt
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedIntFactory

@DeclaredFactory(Quantity.Factory::class)
class Quantity private constructor(value: Int) : TypedInt(value) {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
