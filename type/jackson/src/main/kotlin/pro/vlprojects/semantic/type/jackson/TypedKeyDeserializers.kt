package pro.vlprojects.semantic.type.jackson

import tools.jackson.databind.BeanDescription
import tools.jackson.databind.DeserializationConfig
import tools.jackson.databind.JavaType
import tools.jackson.databind.deser.KeyDeserializers

internal object TypedKeyDeserializers : KeyDeserializers {

    override fun findKeyDeserializer(
        type: JavaType,
        config: DeserializationConfig,
        beanDescRef: BeanDescription.Supplier,
    ) = when {
        type.isTyped() -> TypedKeyDeserializer(type.rawClass, type.resolveTypedFactory(config))
        else -> null
    }
}
