package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.AbstractTyped

abstract class Identifier<V : Any>(value: V) : AbstractTyped<V>(value)
