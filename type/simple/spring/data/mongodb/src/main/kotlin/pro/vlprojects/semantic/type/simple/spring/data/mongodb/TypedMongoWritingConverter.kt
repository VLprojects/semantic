package pro.vlprojects.semantic.type.simple.spring.data.mongodb

import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.data.convert.WritingConverter
import org.springframework.data.mongodb.core.convert.MongoConverter
import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.spring.data.TypedWritingConverter

@WritingConverter
public class TypedMongoWritingConverter(
    supplier: () -> MongoConverter,
) : ConditionalGenericConverter by TypedWritingConverter() {

    // Lazy: the converter is added to the very Mongo converter it delegates to.
    private val mongoConverter by lazy(supplier)

    // Spring Data MongoDB hands the result to the driver as it is, so the value goes as a field of its own class.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val value = (source as Typed<*>?)?.value

        return when (targetType.type) {
            Any::class.java -> value?.let(mongoConverter::convertToMongoType)
            else -> value
        }
    }
}
