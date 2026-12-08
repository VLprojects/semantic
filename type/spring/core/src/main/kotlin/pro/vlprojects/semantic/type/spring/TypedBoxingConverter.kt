package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.TypedFactoryResolver

public class TypedBoxingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    private val factoryResolver = TypedFactoryResolver()

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Any::class.java, Typed::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        sourceType.isTyped() -> false
        !targetType.type.isAnnotationPresent(DeclaredFactory::class.java) -> false
        else -> isConvertibleToValueType(sourceType, targetType)
    }

    // A rejected value needs no catch: the conversion service wraps it in ConversionFailedException.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val factory = factoryResolver.resolveFactory(targetType.type)
        val valueType = resolveValueType(targetType)
        val value = conversionService.convert(source, sourceType, valueType)

        return value?.let(factory::of)
    }

    private fun isConvertibleToValueType(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val valueType = resolveValueType(targetType)

        return conversionService.canConvert(sourceType, valueType)
    }

    private fun resolveValueType(wrapperType: TypeDescriptor): TypeDescriptor {
        val valueClass = factoryResolver.resolveValueClass(wrapperType.type)

        return wrapperType.toValueType(valueClass)
    }
}
