package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed

// Lazy: the converter is added to the very conversion service it delegates to.
public class TypedToValueConverter(
    private val conversionService: () -> ConversionService,
) : ConditionalGenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        targetType.type.isAssignableFrom(sourceType.type) -> false
        targetType.isTyped() -> false
        else -> canConvertFromInternalType(sourceType, targetType)
    }

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor,
    ): Any? = (source as Typed<*>?)?.let { typed -> unwrap(typed, targetType) }

    private fun canConvertFromInternalType(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val externalType = sourceType.resolvableType
        val internalType = externalType
            .`as`(Typed::class.java)
            .getGeneric(0)
            .toClass()
            .let(TypeDescriptor::valueOf)

        return conversionService().canConvert(internalType, targetType)
    }

    private fun unwrap(typed: Typed<*>, targetType: TypeDescriptor): Any? {
        val internalValue = typed.value
        val internalType = TypeDescriptor.forObject(internalValue)

        return conversionService().convert(internalValue, internalType, targetType)
    }
}
