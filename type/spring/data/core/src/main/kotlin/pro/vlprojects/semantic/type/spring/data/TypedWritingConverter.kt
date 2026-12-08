package pro.vlprojects.semantic.type.spring.data

import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.GenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.WritingConverter
import pro.vlprojects.semantic.type.Typed

@WritingConverter
public class TypedWritingConverter : GenericConverter {

    override fun getConvertibleTypes(): Set<ConvertiblePair> = setOf(
        ConvertiblePair(Typed::class.java, Any::class.java),
    )

    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? =
        (source as Typed<*>?)?.value
}
