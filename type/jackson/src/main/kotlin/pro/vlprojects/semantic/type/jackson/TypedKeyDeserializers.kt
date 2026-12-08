package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.TypedFactoryResolver
import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.KeyDeserializers

internal object TypedKeyDeserializers : KeyDeserializers {

    override fun findKeyDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescriptionSupplier: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> createTypedKeyDeserializer(type)
        else -> null
    }

    private fun createTypedKeyDeserializer(wrapperType: JavaType): TypedKeyDeserializer {
        val factory = TypedFactoryResolver.resolveFactory(wrapperType.rawClass)

        return TypedKeyDeserializer(wrapperType.rawClass, factory)
    }
}
