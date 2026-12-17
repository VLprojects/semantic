package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import javax.sql.DataSource
import org.springframework.beans.factory.ObjectProvider
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jdbc.core.convert.JdbcConverter
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcWritingConverter

@Configuration(proxyBeanMethods = false)
@EnableJdbcRepositories
class JdbcConfiguration(
    private val jdbcConverter: ObjectProvider<JdbcConverter>,
) : AbstractJdbcConfiguration() {

    @Bean
    fun dataSource(): DataSource = Database.dataSource

    @Bean
    fun namedParameterJdbcTemplate(dataSource: DataSource) = NamedParameterJdbcTemplate(dataSource)

    @Bean
    fun transactionManager(dataSource: DataSource) = DataSourceTransactionManager(dataSource)

    override fun userConverters() = listOf(
        TypedJdbcReadingConverter(::resolveConversionService),
        TypedJdbcWritingConverter(::resolveConversionService),
    )

    // The converter of JDBC is built from these converters, so they take its conversion service on first use.
    private fun resolveConversionService() = jdbcConverter
        .getObject()
        .conversionService
}
