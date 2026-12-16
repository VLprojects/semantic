package pro.vlprojects.semantic.design.add.predicate.unary.standard

import pro.vlprojects.semantic.design.add.predicate.UNNAMED
import kotlin.reflect.KClass

internal data class SubtypeOf(val type: KClass<*>) : StandardPredicate<KClass<*>>() {
    override val expression get() = "is subtype of ${type.simpleName ?: UNNAMED}"

    // The object types keep Int a subtype of Number, which the primitive int is not, and need no kotlin-reflect.
    override fun evaluate(target: KClass<*>): Boolean = type.javaObjectType.isAssignableFrom(target.javaObjectType)
}
