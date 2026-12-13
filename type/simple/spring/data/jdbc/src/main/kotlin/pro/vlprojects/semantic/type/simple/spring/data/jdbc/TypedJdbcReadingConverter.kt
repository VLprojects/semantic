package pro.vlprojects.semantic.type.simple.spring.data.jdbc

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.data.convert.ReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.TypedReadingConverter

@ReadingConverter
public class TypedJdbcReadingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter by TypedReadingConverter(supplier)
