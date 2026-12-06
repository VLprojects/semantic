package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.AbstractTyped
import pro.vlprojects.semantic.type.TypedFactory

class Quantity private constructor(value: Int) : AbstractTyped<Int>(value) {

    companion object Factory : TypedFactory<Quantity, Int>(
        ::Quantity,
        String::toInt,
        { value -> "$value pcs" },
    )
}
