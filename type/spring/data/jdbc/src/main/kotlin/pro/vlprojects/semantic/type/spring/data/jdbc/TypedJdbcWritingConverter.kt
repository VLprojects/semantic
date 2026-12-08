package pro.vlprojects.semantic.type.spring.data.jdbc

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.core.convert.converter.GenericConverter.ConvertiblePair
import org.springframework.data.convert.WritingConverter
import org.springframework.data.jdbc.core.convert.JdbcColumnTypes
import org.springframework.data.jdbc.core.mapping.JdbcValue
import org.springframework.data.jdbc.support.JdbcUtil
import pro.vlprojects.semantic.type.spring.data.TypedWritingConverter

@WritingConverter
public class TypedJdbcWritingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter {

    // Lazy: the converter may be added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    private val writingConverter = TypedWritingConverter()

    override fun getConvertibleTypes(): Set<ConvertiblePair> = writingConverter.convertibleTypes

    override fun matches(sourceType: TypeDescriptor, targetType: TypeDescriptor): Boolean =
        writingConverter.matches(sourceType, targetType)

    // Spring Data JDBC asks for any object and binds a JdbcValue as it is, so the value gets the column type of a field of its own class.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val value = writingConverter.convert(source, sourceType, targetType)

        return when {
            value == null -> null
            targetType.type.isAssignableFrom(JdbcValue::class.java) -> toJdbcValue(value)
            else -> value
        }
    }

    private fun toJdbcValue(value: Any): JdbcValue {
        val columnClass = JdbcColumnTypes.INSTANCE.resolvePrimitiveType(value.javaClass)
        val columnValue = conversionService.convert(value, columnClass)
        val sqlType = JdbcUtil.targetSqlTypeFor(columnClass)

        return JdbcValue.of(columnValue, sqlType)
    }
}
