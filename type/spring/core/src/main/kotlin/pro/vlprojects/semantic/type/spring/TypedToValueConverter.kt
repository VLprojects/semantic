package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed

public class TypedToValueConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        targetType.type.isAssignableFrom(sourceType.type) -> false
        targetType.isTyped() -> false
        else -> canConvertValue(sourceType, targetType)
    }

    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val internalValue = (source as Typed<*>?)?.value
        val internalType = TypeDescriptor.forObject(internalValue)

        return conversionService.convert(internalValue, internalType, targetType)
    }

    private fun canConvertValue(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val internalType = resolveInternalType(sourceType)

        return conversionService.canConvert(internalType, targetType)
    }

    private fun resolveInternalType(externalType: TypeDescriptor): TypeDescriptor {
        val typedSupertype = externalType.resolvableType.`as`(Typed::class.java)
        val internalClass = typedSupertype.getGeneric(0).toClass()

        return TypeDescriptor.valueOf(internalClass)
    }
}
