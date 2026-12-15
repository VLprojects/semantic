package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedStringFactory

@DeclaredFactory(Email.Factory::class)
class Email private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Email>(::Email)
}
