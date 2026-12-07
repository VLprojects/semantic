package pro.vlprojects.semantic.type.unit.factory

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(IsbnFactory::class)
class Isbn internal constructor(value: String) : TypedString(value)
