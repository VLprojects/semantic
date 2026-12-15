package pro.vlprojects.semantic.type.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedStringFactory

@DeclaredFactory(Sku.Factory::class)
class Sku private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Sku>(::Sku)
}
