package pro.vlprojects.semantic.type.factory

import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance

public fun Class<*>.resolveDeclaredFactory(): TypedFactory<*, *>? = this
    .getAnnotation(DeclaredFactory::class.java)
    ?.value
    ?.resolveInstance()

private fun KClass<out TypedFactory<*, *>>.resolveInstance() = this.objectInstance
    ?: this
        .runCatching { this.createInstance() }
        .getOrElse { failure ->
            throw IllegalStateException("Declared factory has no instance, [factory: ${this.java.name}]", failure)
        }
