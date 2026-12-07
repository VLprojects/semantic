package pro.vlprojects.semantic.type.factory

import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance

public class DeclaredFactoryResolver {

    public fun resolve(type: Class<*>): TypedFactory<*, *>? {
        val declaredFactory = type.getAnnotation(DeclaredFactory::class.java)
            ?: return null

        return this.resolveInstance(declaredFactory.value)
    }

    private fun resolveInstance(factoryClass: KClass<out TypedFactory<*, *>>): TypedFactory<*, *> {
        val objectInstance = factoryClass.objectInstance

        if (objectInstance != null) {
            return objectInstance
        }

        return factoryClass
            .runCatching { this.createInstance() }
            .getOrElse { failure ->
                throw IllegalStateException(
                    "Declared factory has no instance, [factory: ${factoryClass.java.name}]",
                    failure,
                )
            }
    }
}
