package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.TypedStringFactory

class Fragile private constructor(value: String) : TypedString(value) {

    init {
        throw StackOverflowError("Fragile is never created, [value: $value]")
    }

    companion object Factory : TypedStringFactory<Fragile>(::Fragile)
}
