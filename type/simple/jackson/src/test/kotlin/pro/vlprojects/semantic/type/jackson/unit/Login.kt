package pro.vlprojects.semantic.type.jackson.unit

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(Email.Factory::class)
class Login(value: String) : TypedString(value)
