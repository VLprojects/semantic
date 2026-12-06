package pro.vlprojects.semantic.type.unit

import pro.vlprojects.semantic.type.AbstractTyped
import pro.vlprojects.semantic.type.TypedFactory

class Email private constructor(value: String) : AbstractTyped<String>(value) {

    init {
        require('@' in value) { "Email is not valid, [value: $value]" }
    }

    companion object Factory : TypedFactory<Email, String>(::Email, String::toString)
}
