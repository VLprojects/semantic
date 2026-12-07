package pro.vlprojects.semantic.type.spring

import org.springframework.core.ResolvableType
import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.util.ConcurrentReferenceHashMap
import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.DeclaredFactory
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.factory.TypedFactory

public class ValueToTypedConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter is added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    private val factoryResolver = DeclaredFactoryResolver()

    private val factories = ConcurrentReferenceHashMap<Class<*>, TypedFactory<Typed<Any>, Any>>()

    private val internalTypes = ConcurrentReferenceHashMap<Class<*>, TypeDescriptor>()

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Any::class.java, Typed::class.java),
    )

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when {
        sourceType.isTyped() -> false
        !targetType.type.isAnnotationPresent(DeclaredFactory::class.java) -> false
        else -> isConvertibleToInternalType(sourceType, targetType)
    }

    // A rejected value needs no catch: the conversion service wraps it in ConversionFailedException.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val factory = resolveFactory(targetType.type)
        val internalType = resolveInternalType(targetType.type)
        val internalValue = conversionService.convert(source, sourceType, internalType)

        return internalValue?.let(factory::of)
    }

    private fun isConvertibleToInternalType(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean {
        val internalType = resolveInternalType(targetType.type)

        return conversionService.canConvert(sourceType, internalType)
    }

    private fun resolveFactory(externalType: Class<*>) = factories.getOrPut(externalType) {
        factoryResolver.resolve(externalType)
    }

    private fun resolveInternalType(externalType: Class<*>) = internalTypes.getOrPut(externalType) {
        val factory = resolveFactory(externalType)

        resolveFactoryInternalType(factory)
    }

    private fun resolveFactoryInternalType(factory: TypedFactory<*, *>): TypeDescriptor {
        val factorySupertype = ResolvableType.forClass(factory.javaClass).`as`(TypedFactory::class.java)
        val internalClass = factorySupertype.generics.last().toClass()

        return TypeDescriptor.valueOf(internalClass)
    }
}
