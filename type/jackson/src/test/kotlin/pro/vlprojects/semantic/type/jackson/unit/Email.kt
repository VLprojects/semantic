package pro.vlprojects.semantic.type.jackson.unit

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.TypedStringFactory

class Email private constructor(value: String) : TypedString(value) {

    init {
        require('@' in value) { "Email is not valid, [value: $value]" }
    }

    companion object Factory : TypedStringFactory<Email>(::Email)
}
