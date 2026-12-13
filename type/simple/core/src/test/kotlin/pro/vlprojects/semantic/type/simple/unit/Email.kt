package pro.vlprojects.semantic.type.simple.unit

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

class Email private constructor(value: String) : TypedString(value) {

    init {
        require('@' in value) { "Email is not valid, [value: $value]" }
    }

    companion object Factory : TypedStringFactory<Email>(::Email)
}
