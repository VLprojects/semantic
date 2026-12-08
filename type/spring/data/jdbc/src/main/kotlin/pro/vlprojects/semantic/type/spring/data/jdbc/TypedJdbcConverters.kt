package pro.vlprojects.semantic.type.spring.data.jdbc

import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.support.DefaultConversionService
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import pro.vlprojects.semantic.type.spring.data.TypedReadingConverter

public object TypedJdbcConverters {

    private val conversionService by lazy(::createConversionService)

    public fun getConvertersToRegister(): List<Any> = getConvertersToRegister { conversionService }

    public fun getConvertersToRegister(supplier: () -> ConversionService): List<Any> = listOf(
        TypedReadingConverter(supplier),
        TypedJdbcWritingConverter(supplier),
    )

    // The converters of Spring Data JDBC for the values of a column: Timestamp to Instant and back.
    private fun createConversionService() = DefaultConversionService()
        .apply(JdbcCustomConversions()::registerConvertersIn)
}
