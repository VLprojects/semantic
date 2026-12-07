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
        beanDescRef: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> this.createTypedDeserializer(type, config)
        else -> null
    }

    override fun hasDeserializerFor(config: DeserializationConfig, valueType: Class<*>) = valueType.isTyped()

    private fun createTypedDeserializer(type: JavaType, config: DeserializationConfig) = type
        .resolveTypedFactory(this.factoryResolver, config)
        .let { factory -> TypedDeserializer(type, factory, factory.resolveValueType(config)) }
}
