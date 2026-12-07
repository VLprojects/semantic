package pro.vlprojects.semantic.type.factory

import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance

public object DeclaredFactoryResolver {

    public fun resolve(type: Class<*>): TypedFactory<*, *>? = type
        .getAnnotation(DeclaredFactory::class.java)
        ?.value
        ?.let(::resolveInstance)

    private fun resolveInstance(factoryClass: KClass<out TypedFactory<*, *>>) = factoryClass.objectInstance
        ?: factoryClass
            .runCatching { this.createInstance() }
            .getOrElse { failure ->
                throw IllegalStateException(
                    "Declared factory has no instance, [factory: ${factoryClass.java.name}]",
                    failure,
                )
            }
}
