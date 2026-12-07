package pro.vlprojects.semantic.type.spring

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.converter.ConverterRegistry

// The registry is the conversion service the converters delegate to, as in DefaultConversionService.
public fun ConverterRegistry.addTypedConverters() {
    val conversionService = this as ConversionService

    conversionService
        .let(::ValueToTypedConverter)
        .let(::addConverter)
    conversionService
        .let(::TypedToValueConverter)
        .let(::addConverter)
}
