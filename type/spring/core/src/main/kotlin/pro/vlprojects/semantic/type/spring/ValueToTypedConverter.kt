package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.util.ReflectionUtils
import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import java.lang.reflect.Field
import java.lang.reflect.Modifier

public class ValueToTypedConverter(
    private val conversionService: ConversionService,
) : ConditionalGenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Any::class.java, Typed::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        Typed::class.java.isAssignableFrom(sourceType.type) -> false
        resolveFactory(targetType.type) == null -> false
        else -> canConvertToValueType(sourceType, targetType)
    }

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor,
    ): Any? = source
        ?.let { value -> convertToValueType(value, sourceType, targetType) }
        ?.let { value -> createTyped(targetType.type, value) }

    private fun canConvertToValueType(sourceType: TypeDescriptor, targetType: TypeDescriptor) = targetType
        .resolveValueType()
        .let { valueType -> this.conversionService.canConvert(sourceType, valueType) }

    private fun convertToValueType(value: Any, sourceType: TypeDescriptor, targetType: TypeDescriptor) = targetType
        .resolveValueType()
        .let { valueType -> this.conversionService.convert(value, sourceType, valueType) }

    private fun createTyped(type: Class<*>, value: Any) = resolveFactory(type)
        ?.of(value)
        ?: error("Typed value has no factory, [type: ${type.name}]")

    @Suppress("UNCHECKED_CAST")
    private fun resolveFactory(type: Class<*>) = ReflectionUtils
        .findField(type, FACTORY, TypedFactory::class.java)
        ?.takeIf { field -> field.isStaticOf(type) }
        ?.also(ReflectionUtils::makeAccessible)
        ?.let { field -> ReflectionUtils.getField(field, null) as TypedFactory<*, Any>? }

    private fun Field.isStaticOf(type: Class<*>) = when {
        this.declaringClass != type -> false
        else -> this.modifiers.let(Modifier::isStatic)
    }

    private companion object {

        const val FACTORY = "Factory"
    }
}
