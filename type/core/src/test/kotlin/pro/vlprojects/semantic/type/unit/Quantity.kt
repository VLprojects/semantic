package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.TypedInt
import pro.vlprojects.semantic.type.TypedIntFactory

class Quantity private constructor(value: Int) : TypedInt(value) {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
