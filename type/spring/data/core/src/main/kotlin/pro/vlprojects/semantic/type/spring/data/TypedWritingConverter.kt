package pro.vlprojects.semantic.type.spring.data

import org.springframework.core.ResolvableType
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.WritingConverter
import org.springframework.util.ClassUtils
import pro.vlprojects.semantic.type.Typed

@WritingConverter
public class TypedWritingConverter : ConditionalGenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    // Object is the value of the store as it is; another target is left to the converters of the store.
    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when (targetType.type) {
        Any::class.java -> true
        else -> ClassUtils.isAssignable(targetType.type, resolveInternalClass(sourceType))
    }

    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? =
        (source as Typed<*>?)?.value

    private fun resolveInternalClass(externalType: TypeDescriptor) = externalType
        .resolvableType
        .`as`(Typed::class.java)
        .generics
        .first()
        .let(ResolvableType::toClass)
}
