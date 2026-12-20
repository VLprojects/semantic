package pro.vlprojects.semantic.type.simple.spring

import org.springframework.core.ResolvableType
import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.simple.Typed

internal fun TypeDescriptor.isTyped() = Typed::class.java.isAssignableFrom(this.type)

// Keeps the annotations of the typed value, so @DateTimeFormat and @NumberFormat reach its value.
internal fun TypeDescriptor.toValueType(valueClass: Class<*>): TypeDescriptor {
    val valueType = ResolvableType.forClass(valueClass)

    return TypeDescriptor(valueType, valueClass, this.annotations)
}
