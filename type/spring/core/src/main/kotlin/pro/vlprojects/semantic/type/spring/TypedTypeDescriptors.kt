package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.Typed

internal fun TypeDescriptor.resolveValueType() = this.resolvableType
    .`as`(Typed::class.java)
    .getGeneric(0)
    .resolve(Any::class.java)
    .let(TypeDescriptor::valueOf)
