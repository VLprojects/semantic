package pro.vlprojects.semantic.type.jackson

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
        type.isTyped() -> this.createTypedDeserializer(type, config)
        else -> null
    }

    override fun hasDeserializerFor(config: DeserializationConfig, type: Class<*>) = type.isTyped()

    private fun createTypedDeserializer(wrapper: JavaType, config: DeserializationConfig): TypedDeserializer {
        val factory = this.factoryResolver.resolve(wrapper, config)
        val primitive = this.factoryResolver.resolvePrimitiveType(factory, config)

        return TypedDeserializer(wrapper, factory, primitive)
    }
}
