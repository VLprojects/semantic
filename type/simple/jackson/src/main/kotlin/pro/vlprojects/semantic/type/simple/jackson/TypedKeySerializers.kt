package pro.vlprojects.semantic.type.simple.jackson

import com.fasterxml.jackson.annotation.JsonFormat
import tools.jackson.databind.BeanDescription
import tools.jackson.databind.JavaType
import tools.jackson.databind.SerializationConfig
import tools.jackson.databind.ser.Serializers

internal object TypedKeySerializers : Serializers.Base() {

    override fun findSerializer(
        config: SerializationConfig,
        type: JavaType,
        beanDescriptionSupplier: BeanDescription.Supplier,
        formatOverrides: JsonFormat.Value?,
    ) = when {
        type.isTyped() -> TypedKeySerializer
        else -> null
    }
}
