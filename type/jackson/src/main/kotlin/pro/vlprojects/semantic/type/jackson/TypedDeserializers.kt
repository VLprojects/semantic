package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.factory.TypedFactory
import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.Deserializers

internal class TypedDeserializers(
    private val factoryResolver: DeclaredFactoryResolver,
) : Deserializers.Base() {

    override fun findBeanDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescriptionSupplier: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> this.createTypedDeserializer(type, config)
        else -> null
    }

    override fun hasDeserializerFor(config: DeserializationConfig, type: Class<*>) = type.isTyped()

    private fun createTypedDeserializer(wrapper: JavaType, config: DeserializationConfig): TypedDeserializer {
        val factory = this.factoryResolver.resolve(wrapper.rawClass)
        val primitive = this.resolvePrimitiveType(factory, config)

        return TypedDeserializer(wrapper, factory, primitive)
    }

    private fun resolvePrimitiveType(factory: TypedFactory<*, *>, config: DeserializationConfig): JavaType {
        val factoryType = config.constructType(factory.javaClass)
        val factoryGenericParameters = config.typeFactory.findTypeParameters(factoryType, TypedFactory::class.java)

        return factoryGenericParameters.last()
    }
}
