package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import kotlin.reflect.KClass
import kotlin.reflect.full.allSupertypes
import kotlin.reflect.full.createInstance

public class DeclaredFactoryResolver {

    // The factory is checked to create the type, so it accepts the primitive the type wraps.
    @Suppress("UNCHECKED_CAST")
    public fun resolve(type: Class<*>): TypedFactory<Typed<Any>, Any> {
        val declaredFactory = type.getAnnotation(DeclaredFactory::class.java)

        requireNotNull(declaredFactory) { "Typed has no declared factory, [type: ${type.name}]" }

        val factoryClass = declaredFactory.value
        val createdType = this
            .resolveTypeArguments(factoryClass)
            .first()

        require(createdType == type.kotlin) {
            "Declared factory creates another type, [type: ${type.name}, factory: ${factoryClass.java.name}]"
        }

        return this.resolveInstance(factoryClass) as TypedFactory<Typed<Any>, Any>
    }

    public fun resolvePrimitiveType(factory: TypedFactory<*, *>): Class<*> = this
        .resolveTypeArguments(factory::class)
        .last()
        .javaObjectType

    private fun resolveTypeArguments(factoryClass: KClass<out TypedFactory<*, *>>) = factoryClass
        .allSupertypes
        .single { supertype -> supertype.classifier == TypedFactory::class }
        .arguments
        .map { argument -> argument.type?.classifier as KClass<*> }

    private fun resolveInstance(factoryClass: KClass<out TypedFactory<*, *>>): TypedFactory<*, *> {
        val objectInstance = factoryClass.objectInstance

        if (objectInstance != null) {
            return objectInstance
        }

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
