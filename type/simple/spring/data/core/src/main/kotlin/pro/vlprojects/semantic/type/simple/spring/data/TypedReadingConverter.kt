package pro.vlprojects.semantic.type.simple.spring.data

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.ReadingConverter
import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.factory.DeclaredFactory
import pro.vlprojects.semantic.type.simple.resolver.TypedResolver

@ReadingConverter
public class TypedReadingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service of the store it delegates to.
    private val conversionService by lazy(supplier)

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Any::class.java, Typed::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        Typed::class.java.isAssignableFrom(sourceType.type) -> false
        !targetType.type.isAnnotationPresent(DeclaredFactory::class.java) -> false
        else -> conversionService.canConvert(sourceType, resolveValueType(targetType.type))
    }

    // A rejected value needs no catch: the conversion service wraps it in ConversionFailedException.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val factory = TypedResolver.resolveFactory(targetType.type)
        val valueType = resolveValueType(targetType.type)
        val value = conversionService.convert(source, sourceType, valueType)

        return value?.let(factory::of)
    }

    private fun resolveValueType(wrapperClass: Class<*>) = wrapperClass
        .let(TypedResolver::resolveValueClass)
        .let(TypeDescriptor::valueOf)
}
