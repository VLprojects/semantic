package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import kotlin.reflect.KClass
import kotlin.reflect.KClassifier
import kotlin.reflect.full.allSupertypes
import kotlin.reflect.full.createInstance

public class TypedFactoryResolver {

    private val factories = object : ClassValue<TypedFactory<Typed<Any>, Any>>() {

        override fun computeValue(type: Class<*>) = type
            .let(::resolveFactoryClass)
            .let(::resolveInstance)
            .let(::cast)
    }

    private val valueClasses = object : ClassValue<Class<*>>() {

        override fun computeValue(type: Class<*>) = type
            .let(::resolveFactoryClass)
            .let(::resolveFactoryValueClass)
    }

    public fun resolveFactory(type: Class<*>): TypedFactory<Typed<Any>, Any> = factories.get(type)

    public fun resolveValueClass(type: Class<*>): Class<*> = valueClasses.get(type)

    private fun resolveFactoryClass(type: Class<*>): KClass<out TypedFactory<*, *>> {
        checkDeclaredFactory(type)

        val annotation = type.getAnnotation(DeclaredFactory::class.java)
        val factoryClass = annotation.value

        checkExternalType(type, factoryClass)

        return factoryClass
    }

    private fun checkDeclaredFactory(type: Class<*>) {
        require(type.isAnnotationPresent(DeclaredFactory::class.java)) {
            "Typed has no declared factory, [type: ${type.name}]"
        }
    }

    private fun checkExternalType(type: Class<*>, factoryClass: KClass<out TypedFactory<*, *>>) {
        val externalType = resolveExternalType(factoryClass)

        require(externalType == type.kotlin) {
            "Declared factory creates another type, [type: ${type.name}, factory: ${factoryClass.java.name}]"
        }
    }

    private fun resolveFactoryValueClass(factoryClass: KClass<out TypedFactory<*, *>>): Class<*> {
        val factorySupertype = resolveFactorySupertype(factoryClass)
        val valueClass = factorySupertype.arguments.last().type?.classifier as? KClass<*>

        require(valueClass != null) {
            "Typed factory takes a value of no class, [factory: ${factoryClass.java.name}]"
        }

        return valueClass.javaObjectType
    }

    private fun resolveExternalType(factoryClass: KClass<out TypedFactory<*, *>>): KClassifier? {
        val factorySupertype = resolveFactorySupertype(factoryClass)
        val externalTypeArgument = factorySupertype.arguments.first()

        return externalTypeArgument.type?.classifier
    }

    private fun resolveFactorySupertype(factoryClass: KClass<out TypedFactory<*, *>>) = factoryClass
        .allSupertypes
        .single { supertype -> supertype.classifier == TypedFactory::class }

    private fun resolveInstance(factoryClass: KClass<out TypedFactory<*, *>>) = factoryClass.objectInstance
        ?: instantiate(factoryClass)

    // The factory is checked to create the type, so it accepts the value the type wraps.
    @Suppress("UNCHECKED_CAST")
    private fun cast(factory: TypedFactory<*, *>) = factory as TypedFactory<Typed<Any>, Any>

    private fun instantiate(factoryClass: KClass<out TypedFactory<*, *>>) = factoryClass
        .runCatching { this.createInstance() }
        .getOrElse { failure ->
            throw IllegalArgumentException(
                "Declared factory has no instance, [factory: ${factoryClass.java.name}]",
                failure,
            )
        }
}
