package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed

public class TypedToValueConverter(
    private val conversionService: ConversionService,
) : ConditionalGenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        targetType.type.isAssignableFrom(sourceType.type) -> false
        Typed::class.java.isAssignableFrom(targetType.type) -> false
        else -> canConvertValue(sourceType, targetType)
    }

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor,
    ): Any? = (source as Typed<*>?)
        ?.value
        ?.let { value -> convertValue(value, targetType) }

    private fun canConvertValue(sourceType: TypeDescriptor, targetType: TypeDescriptor) = sourceType
        .resolveValueType()
        .let { valueType -> this.conversionService.canConvert(valueType, targetType) }

    private fun convertValue(value: Any, targetType: TypeDescriptor) = value
        .let(TypeDescriptor::forObject)
        .let { valueType -> this.conversionService.convert(value, valueType, targetType) }
}
