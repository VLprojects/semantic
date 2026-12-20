package pro.vlprojects.semantic.type.simple.unit

import pro.vlprojects.semantic.type.simple.TypedInt
import pro.vlprojects.semantic.type.simple.comparison.TypedComparable
import pro.vlprojects.semantic.type.simple.factory.TypedIntFactory

class Quantity private constructor(value: Int) : TypedInt(value), TypedComparable<Quantity> {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
