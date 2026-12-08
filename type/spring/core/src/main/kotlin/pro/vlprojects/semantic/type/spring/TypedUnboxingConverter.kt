package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed

public class TypedUnboxingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val valueType = resolveValueType(sourceType)

        return when {
            targetType.type.isAssignableFrom(sourceType.type) -> false
            targetType.isTyped() -> false
            else -> conversionService.canConvert(valueType, targetType)
        }
    }

    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val value = (source as Typed<*>?)?.value
        val valueType = value?.javaClass?.let(sourceType::toValueType)

        return conversionService.convert(value, valueType, targetType)
    }

    private fun resolveValueType(wrapperType: TypeDescriptor): TypeDescriptor {
        val typedSupertype = wrapperType.resolvableType.`as`(Typed::class.java)
        val valueClass = typedSupertype.generics.first().toClass()

        return wrapperType.toValueType(valueClass)
    }
}
