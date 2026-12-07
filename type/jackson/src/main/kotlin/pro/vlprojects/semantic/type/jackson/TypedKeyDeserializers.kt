package pro.vlprojects.semantic.type.jackson

import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.KeyDeserializers

internal class TypedKeyDeserializers(
    private val factoryResolver: DeclaredFactoryResolver,
) : KeyDeserializers {

    override fun findKeyDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescriptionSupplier: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> this.createTypedKeyDeserializer(type)
        else -> null
    }

    private fun createTypedKeyDeserializer(wrapper: JavaType): TypedKeyDeserializer {
        val factory = this.factoryResolver.resolve(wrapper.rawClass)

        return TypedKeyDeserializer(wrapper.rawClass, factory)
    }
}
