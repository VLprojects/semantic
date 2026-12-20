package pro.vlprojects.semantic.type.simple.unit.factory

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(Sku.Factory::class)
class Ean(value: String) : TypedString(value)
