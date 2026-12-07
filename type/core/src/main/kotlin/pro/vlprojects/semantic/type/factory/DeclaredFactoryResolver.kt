package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import kotlin.reflect.KClass
import kotlin.reflect.KClassifier
import kotlin.reflect.full.allSupertypes
import kotlin.reflect.full.createInstance

public class DeclaredFactoryResolver {

    // The factory is checked to create the type, so it accepts the primitive the type wraps.
    @Suppress("UNCHECKED_CAST")
    public fun resolve(type: Class<*>): TypedFactory<Typed<Any>, Any> {
        val declaredFactory = type.getAnnotation(DeclaredFactory::class.java)

        requireNotNull(declaredFactory) { "Typed has no declared factory, [type: ${type.name}]" }

        val factoryClass = declaredFactory.value
        val createdType = this.resolveCreatedType(factoryClass)

        require(createdType == type.kotlin) {
            "Declared factory creates another type, [type: ${type.name}, factory: ${factoryClass.java.name}]"
        }

        return this.resolveInstance(factoryClass) as TypedFactory<Typed<Any>, Any>
    }

    private fun resolveCreatedType(factoryClass: KClass<out TypedFactory<*, *>>): KClassifier? {
        val supertypes = factoryClass.allSupertypes
        val factorySupertype = supertypes.single { supertype -> supertype.classifier == TypedFactory::class }
        val createdTypeArgument = factorySupertype.arguments.first()

        return createdTypeArgument.type?.classifier
    }

    private fun resolveInstance(factoryClass: KClass<out TypedFactory<*, *>>): TypedFactory<*, *> {
        val objectInstance = factoryClass.objectInstance

        if (objectInstance != null) {
            return objectInstance
        }

        return this.create(factoryClass)
    }

    private fun create(factoryClass: KClass<out TypedFactory<*, *>>): TypedFactory<*, *> {
        return factoryClass
            .runCatching { this.createInstance() }
            .getOrElse { failure ->
                throw IllegalArgumentException(
                    "Declared factory has no instance, [factory: ${factoryClass.java.name}]",
                    failure,
                )
            }
    }
}
