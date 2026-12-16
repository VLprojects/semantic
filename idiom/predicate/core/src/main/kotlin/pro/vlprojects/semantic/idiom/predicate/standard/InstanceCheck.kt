package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.idiom.predicate.UNNAMED
import kotlin.reflect.KClass

internal data class InstanceCheck(val type: KClass<*>) : StandardPredicate<Any?>() {
    override val expression get() = "isInstanceOf(${type.simpleName ?: UNNAMED})"

    override fun evaluate(target: Any?): Boolean = type.isInstance(target)
}
