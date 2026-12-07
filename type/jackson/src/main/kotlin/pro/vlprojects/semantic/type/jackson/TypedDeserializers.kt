package pro.vlprojects.semantic.type.jackson

import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.Deserializers

internal object TypedDeserializers : Deserializers.Base() {

    override fun findBeanDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescRef: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> type.toTypedDeserializer(config)
        else -> null
    }

    override fun hasDeserializerFor(config: DeserializationConfig, valueType: Class<*>) = valueType.isTyped()

    private fun JavaType.toTypedDeserializer(config: DeserializationConfig) = this
        .resolveTypedFactory(config)
        .let { factory -> TypedDeserializer(this, factory, factory.resolveValueType(config)) }
}
