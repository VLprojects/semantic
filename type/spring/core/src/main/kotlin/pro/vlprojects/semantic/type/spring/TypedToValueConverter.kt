package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed

public class TypedToValueConverter(
    conversionServiceSupplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service it delegates to.
    private val conversionService by lazy(conversionServiceSupplier)

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        targetType.type.isAssignableFrom(sourceType.type) -> false
        targetType.isTyped() -> false
        else -> canConvertInternalType(sourceType, targetType)
    }

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor,
    ): Any? = (source as Typed<*>?)?.let { typed -> convertInternalValue(typed, targetType) }

    private fun canConvertInternalType(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val externalType = sourceType.resolvableType
        val internalType = externalType
            .`as`(Typed::class.java)
            .getGeneric(0)
            .toClass()
            .let(TypeDescriptor::valueOf)

        return conversionService.canConvert(internalType, targetType)
    }

    private fun convertInternalValue(typed: Typed<*>, targetType: TypeDescriptor): Any? {
        val internalValue = typed.value
        val internalType = TypeDescriptor.forObject(internalValue)

        return conversionService.convert(internalValue, internalType, targetType)
    }
}
