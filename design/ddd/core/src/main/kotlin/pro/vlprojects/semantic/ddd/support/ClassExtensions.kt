package pro.vlprojects.semantic.ddd.support

import pro.vlprojects.semantic.format.toKebabCase
import kotlin.reflect.KClass

// Published, since the reified factory of an event metadata inlines it into the caller.
@PublishedApi
internal fun KClass<*>.toTypeName(): String = this.simpleName?.toKebabCase()
    ?: error("A class without a name has no type name, [class: $this]")
