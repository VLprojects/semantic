package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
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
        val primitive = this.factoryResolver
            .resolvePrimitiveType(factory)
            .let(config::constructType)

        return TypedDeserializer(wrapper, factory, primitive)
    }
}
