package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.TypedString
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory

@DeclaredFactory(Topic.Factory::class)
class Topic private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Topic>(::Topic)
}
