package pro.vlprojects.semantic.type.spring.data

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.ReadingConverter
import org.springframework.util.ConcurrentReferenceHashMap
import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.factory.TypedFactory

@ReadingConverter
public class TypedReadingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service of the store it delegates to.
    private val conversionService by lazy(supplier)

    private val factoryResolver = DeclaredFactoryResolver()

    private val factories = ConcurrentReferenceHashMap<Class<*>, TypedFactory<Typed<Any>, Any>>()

    private val internalTypes = ConcurrentReferenceHashMap<Class<*>, TypeDescriptor>()

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Any::class.java, Typed::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        Typed::class.java.isAssignableFrom(sourceType.type) -> false
        !targetType.type.isAnnotationPresent(DeclaredFactory::class.java) -> false
        else -> conversionService.canConvert(sourceType, resolveInternalType(targetType.type))
    }

    // A rejected value needs no catch: the conversion service wraps it in ConversionFailedException.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val factory = resolveFactory(targetType.type)
        val internalType = resolveInternalType(targetType.type)
        val internalValue = conversionService.convert(source, sourceType, internalType)

        return internalValue?.let(factory::of)
    }

    private fun resolveFactory(externalType: Class<*>) = factories.getOrPut(externalType) {
        factoryResolver.resolve(externalType)
    }

    private fun resolveInternalType(externalType: Class<*>) = internalTypes.getOrPut(externalType) {
        externalType
            .let(factoryResolver::resolveInternalClass)
            .let(TypeDescriptor::valueOf)
    }
}
