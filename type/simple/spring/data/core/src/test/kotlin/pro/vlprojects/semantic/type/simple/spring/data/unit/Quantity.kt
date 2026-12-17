package pro.vlprojects.semantic.type.simple.spring.data.unit

import pro.vlprojects.semantic.type.simple.TypedLong
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory

@DeclaredFactory(Quantity.Factory::class)
class Quantity private constructor(value: Long) : TypedLong(value) {

    companion object Factory : TypedLongFactory<Quantity>(::Quantity)
}
