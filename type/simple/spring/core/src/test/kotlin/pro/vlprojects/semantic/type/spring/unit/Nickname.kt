package pro.vlprojects.semantic.type.spring.unit

import pro.vlprojects.semantic.type.Typed

data class Nickname(override val value: String) : Typed<String>
