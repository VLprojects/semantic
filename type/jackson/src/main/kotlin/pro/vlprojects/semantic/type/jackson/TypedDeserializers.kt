package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.TypedFactory
import pro.vlprojects.semantic.type.factory.TypedFactoryResolver
import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.Deserializers

internal class TypedDeserializers(
    private val factoryResolver: TypedFactoryResolver,
) : Deserializers.Base() {

    override fun findBeanDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescriptionSupplier: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> createTypedDeserializer(type, config)
        else -> null
    }

    override fun hasDeserializerFor(config: DeserializationConfig, type: Class<*>) = type.isTyped()

    private fun createTypedDeserializer(externalType: JavaType, config: DeserializationConfig): TypedDeserializer {
        val factory = factoryResolver.resolveFactory(externalType.rawClass)
        val internalType = resolveInternalType(factory, config)

        return TypedDeserializer(externalType, factory, internalType)
    }

    private fun resolveInternalType(factory: TypedFactory<*, *>, config: DeserializationConfig): JavaType {
        val factoryType = config.constructType(factory.javaClass)
        val factoryGenericParameters = config.typeFactory.findTypeParameters(factoryType, TypedFactory::class.java)

        return factoryGenericParameters.last()
    }
}
