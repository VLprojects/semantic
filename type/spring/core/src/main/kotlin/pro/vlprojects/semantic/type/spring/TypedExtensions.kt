package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.TypeDescriptor
import pro.vlprojects.semantic.type.Typed

internal fun TypeDescriptor.isTyped() = Typed::class.java.isAssignableFrom(this.type)
