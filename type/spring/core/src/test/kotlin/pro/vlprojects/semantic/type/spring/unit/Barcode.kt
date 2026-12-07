package pro.vlprojects.semantic.type.spring.unit

import pro.vlprojects.semantic.type.TypedLong
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(BarcodeFactory::class)
class Barcode internal constructor(value: Long) : TypedLong(value)
