package pro.vlprojects.semantic.type.simple.resolver

import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.factory.TypedFactory
import kotlin.reflect.KClass
import kotlin.reflect.KClassifier
import kotlin.reflect.full.allSupertypes
import kotlin.reflect.full.createInstance

public object TypedResolver {

    private val factories = Cache(::resolveDeclaredFactory)

    private val valueClasses = Cache(::resolveTypedValueClass)

    public fun resolveFactory(wrapperClass: Class<*>): TypedFactory<Typed<Any>, Any> = factories.get(wrapperClass)

    public fun resolveValueClass(wrapperClass: Class<*>): Class<*> = valueClasses.get(wrapperClass)

    private fun resolveDeclaredFactory(wrapperClass: Class<*>) = wrapperClass
        .let(::resolveDeclaredFactoryClass)
        .let(::resolveInstance)
        .let(::cast)

    private fun resolveTypedValueClass(wrapperClass: Class<*>): Class<*> {
        val typedSupertype = wrapperClass.kotlin
            .allSupertypes
            .singleOrNull { supertype -> supertype.classifier == Typed::class }
        val valueClass = typedSupertype?.arguments?.first()?.type?.classifier as? KClass<*>

        return valueClass?.javaObjectType
            ?: Any::class.java
    }

    private fun resolveDeclaredFactoryClass(wrapperClass: Class<*>): KClass<out TypedFactory<*, *>> {
        checkDeclaredFactory(wrapperClass)

        val annotation = wrapperClass.getAnnotation(DeclaredFactory::class.java)
        val factoryClass = annotation.value

        checkWrapperClass(wrapperClass, factoryClass)

        return factoryClass
    }

    private fun checkDeclaredFactory(wrapperClass: Class<*>) {
        require(wrapperClass.isAnnotationPresent(DeclaredFactory::class.java)) {
            "Typed has no declared factory, [type: ${wrapperClass.name}]"
        }
    }

    private fun checkWrapperClass(wrapperClass: Class<*>, factoryClass: KClass<out TypedFactory<*, *>>) {
        val createdClass = resolveWrapperClass(factoryClass)

        require(createdClass == wrapperClass.kotlin) {
            "Declared factory creates another type, [type: ${wrapperClass.name}, factory: ${factoryClass.java.name}]"
        }
    }

    private fun resolveWrapperClass(factoryClass: KClass<out TypedFactory<*, *>>): KClassifier? {
        val factorySupertype = resolveFactorySupertype(factoryClass)
        val wrapperTypeArgument = factorySupertype.arguments.first()

        return wrapperTypeArgument.type?.classifier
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
