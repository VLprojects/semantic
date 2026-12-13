package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.TypedLong
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory

@DeclaredFactory(BonusFactory::class)
class Bonus internal constructor(value: Long) : TypedLong(value)
