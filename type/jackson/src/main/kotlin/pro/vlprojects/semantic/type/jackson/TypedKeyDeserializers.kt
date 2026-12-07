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
        beanDescRef: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> TypedKeyDeserializer(type.rawClass, type.resolveTypedFactory(this.factoryResolver, config))
        else -> null
    }
}
