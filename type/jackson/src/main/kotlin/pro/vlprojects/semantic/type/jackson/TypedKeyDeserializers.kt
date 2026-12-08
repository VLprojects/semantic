package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.TypedFactoryResolver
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
        type.isTyped() -> createTypedKeyDeserializer(type)
        else -> null
    }

    private fun createTypedKeyDeserializer(externalType: JavaType): TypedKeyDeserializer {
        val factory = factoryResolver.resolveFactory(externalType.rawClass)

        return TypedKeyDeserializer(externalType.rawClass, factory)
    }
}
