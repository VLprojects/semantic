package pro.vlprojects.semantic.type.simple.spring.data.jdbc

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.data.convert.WritingConverter
import org.springframework.data.jdbc.core.convert.JdbcColumnTypes
import org.springframework.data.jdbc.core.mapping.JdbcValue
import org.springframework.data.jdbc.support.JdbcUtil
import pro.vlprojects.semantic.type.simple.Typed
import pro.vlprojects.semantic.type.simple.spring.data.TypedWritingConverter

@WritingConverter
public class TypedJdbcWritingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter by TypedWritingConverter() {

    // Lazy: the converter may be added to the very conversion service it delegates to.
    private val conversionService by lazy(supplier)

    // Spring Data JDBC asks for Object and binds a JdbcValue as it is, so the value takes the column type of its class.
    override fun convert(source: Any?, sourceType: TypeDescriptor, targetType: TypeDescriptor): Any? {
        val value = (source as Typed<*>?)?.value

        return when (targetType.type) {
            Any::class.java -> value?.let(::toJdbcValue)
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
