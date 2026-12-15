package pro.vlprojects.semantic.type.spring.data.mongodb

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.converter.ConditionalGenericConverter
import org.springframework.data.convert.ReadingConverter
import pro.vlprojects.semantic.type.spring.data.TypedReadingConverter

@ReadingConverter
public class TypedMongoReadingConverter(
    supplier: () -> ConversionService,
) : ConditionalGenericConverter by TypedReadingConverter(supplier)
