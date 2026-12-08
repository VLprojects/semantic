package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.Typed
import tools.jackson.databind.JavaType

internal fun JavaType.isTyped() = this.isTypeOrSubTypeOf(Typed::class.java)

internal fun Class<*>.isTyped() = Typed::class.java.isAssignableFrom(this)
