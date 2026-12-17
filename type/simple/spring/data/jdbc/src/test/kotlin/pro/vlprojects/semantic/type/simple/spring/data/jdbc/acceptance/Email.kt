package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

@DeclaredFactory(Email.Factory::class)
class Email private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Email>(::Email)
}
