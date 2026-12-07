package pro.vlprojects.semantic.type.jackson

import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.KeyDeserializers

internal class TypedKeyDeserializers(
    private val factoryResolver: TypedFactoryResolver,
) : KeyDeserializers {

    override fun findKeyDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescriptionSupplier: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> this.createTypedKeyDeserializer(type, config)
        else -> null
    }

    private fun createTypedKeyDeserializer(wrapper: JavaType, config: DeserializationConfig): TypedKeyDeserializer {
        val factory = this.factoryResolver.resolve(wrapper, config)

        return TypedKeyDeserializer(wrapper.rawClass, factory)
    }
}
