package pro.vlprojects.semantic.type.spring

import org.springframework.core.ResolvableType
import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.Typed

internal fun TypeDescriptor.isTyped() = Typed::class.java.isAssignableFrom(this.type)

// Keeps the annotations of the typed value, so @DateTimeFormat and @NumberFormat reach its value.
internal fun TypeDescriptor.toInternalType(internalClass: Class<*>): TypeDescriptor {
    val internalType = ResolvableType.forClass(internalClass)

    return TypeDescriptor(internalType, internalClass, this.annotations)
}
