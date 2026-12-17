package pro.vlprojects.semantic.type.simple.unit.factory

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(IsbnFactory::class)
class Isbn internal constructor(value: String) : TypedString(value)
