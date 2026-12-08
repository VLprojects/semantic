package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.AbstractTyped

abstract class Identifier<V : Any>(value: V) : AbstractTyped<V>(value)
