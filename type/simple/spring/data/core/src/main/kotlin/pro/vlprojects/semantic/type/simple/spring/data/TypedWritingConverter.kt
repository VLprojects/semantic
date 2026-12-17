package pro.vlprojects.semantic.type.simple.spring.data

import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.WritingConverter
import org.springframework.util.ClassUtils
import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.resolver.TypedResolver

@WritingConverter
public class TypedWritingConverter : ConditionalGenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    // Object is the value of the store as it is; another target is left to the converters of the store.
    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean = when (targetType.type) {
        Any::class.java -> true
        else -> isAssignableFromValueClass(targetType, sourceType)
    }

    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? =
        (source as Typed<*>?)?.value

    private fun isAssignableFromValueClass(targetType: TypeDescriptor, wrapperType: TypeDescriptor): Boolean {
        val valueClass = TypedResolver.resolveValueClass(wrapperType.type)

        return ClassUtils.isAssignable(targetType.type, valueClass)
    }
}
