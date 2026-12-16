package pro.vlprojects.semantic.design.add.predicate.unary.standard

import pro.vlprojects.semantic.design.add.predicate.UNNAMED
import kotlin.reflect.KClass

internal data class InstanceOf(val type: KClass<*>) : StandardPredicate<Any?>() {
    override val expression get() = "is instance of ${type.simpleName ?: UNNAMED}"

    override fun evaluate(target: Any?): Boolean = type.isInstance(target)
}
