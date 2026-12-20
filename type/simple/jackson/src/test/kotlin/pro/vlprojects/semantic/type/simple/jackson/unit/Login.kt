package pro.vlprojects.semantic.type.simple.jackson.unit

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(Email.Factory::class)
class Login(value: String) : TypedString(value)
