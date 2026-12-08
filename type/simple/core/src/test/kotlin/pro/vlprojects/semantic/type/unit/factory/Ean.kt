package pro.vlprojects.semantic.type.unit.factory

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(Sku.Factory::class)
class Ean(value: String) : TypedString(value)
