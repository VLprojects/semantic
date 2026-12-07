package pro.vlprojects.semantic.type.jackson.unit

import pro.vlprojects.semantic.type.TypedInt
import pro.vlprojects.semantic.type.factory.TypedIntFactory

class Quantity private constructor(value: Int) : TypedInt(value) {

    companion object Factory : TypedIntFactory<Quantity>(::Quantity)
}
