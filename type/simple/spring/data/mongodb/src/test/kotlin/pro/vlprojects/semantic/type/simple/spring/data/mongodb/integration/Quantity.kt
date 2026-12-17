package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.simple.TypedInt
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedIntFactory

@DeclaredFactory(Quantity.Factory::class)
class Quantity private constructor(value: Int) : TypedInt(value) {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
