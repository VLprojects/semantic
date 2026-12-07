package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.TypedInt
import pro.vlprojects.semantic.type.comparison.ComparableTyped
import pro.vlprojects.semantic.type.factory.TypedIntFactory

class Quantity private constructor(value: Int) : TypedInt(value), ComparableTyped<Int> {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
