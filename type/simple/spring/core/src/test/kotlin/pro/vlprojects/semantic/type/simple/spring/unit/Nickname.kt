package pro.vlprojects.semantic.type.simple.spring.unit

import pro.vlprojects.semantic.type.simple.Typed

data class Nickname(override val value: String) : Typed<String>
