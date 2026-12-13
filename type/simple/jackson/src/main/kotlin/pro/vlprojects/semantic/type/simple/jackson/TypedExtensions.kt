package pro.vlprojects.semantic.type.simple.jackson

import pro.vlprojects.semantic.type.simple.Typed
import tools.jackson.databind.JavaType

internal fun JavaType.isTyped() = this.isTypeOrSubTypeOf(Typed::class.java)

internal fun Class<*>.isTyped() = Typed::class.java.isAssignableFrom(this)
