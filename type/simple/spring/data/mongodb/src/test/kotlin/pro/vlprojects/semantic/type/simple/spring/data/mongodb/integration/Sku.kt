package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

@DeclaredFactory(Sku.Factory::class)
class Sku private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Sku>(::Sku)
}
