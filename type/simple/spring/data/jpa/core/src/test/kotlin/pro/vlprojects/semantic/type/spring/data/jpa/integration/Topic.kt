package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.TypedString
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedStringFactory

@DeclaredFactory(Topic.Factory::class)
class Topic private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Topic>(::Topic)
}
