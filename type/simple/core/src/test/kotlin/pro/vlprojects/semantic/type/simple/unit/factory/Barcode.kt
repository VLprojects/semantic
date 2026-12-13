package pro.vlprojects.semantic.type.simple.unit.factory

import pro.vlprojects.semantic.type.simple.TypedLong
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(BarcodeFactory::class)
class Barcode internal constructor(value: Long) : TypedLong(value)
