package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.TypedLong
import pro.vlprojects.semantic.type.factory.DeclaredFactory

@DeclaredFactory(BonusFactory::class)
class Bonus internal constructor(value: Long) : TypedLong(value)
