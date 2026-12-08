package pro.vlprojects.semantic.type.spring.data

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.data.convert.ReadingConverter
import pro.vlprojects.semantic.type.spring.TypedBoxingConverter

@ReadingConverter
public class TypedReadingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter by TypedBoxingConverter(supplier)
