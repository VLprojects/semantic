package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

@DeclaredFactory(Email.Factory::class)
class Email private constructor(value: String) : TypedString(value) {

    init {
        require('@' in value) { "Email is not valid, [value: $value]" }
    }

    companion object Factory : TypedStringFactory<Email>(::Email)
}
