package pro.vlprojects.semantic.type.simple.spring.boot.data.jdbc

import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.data.jdbc.autoconfigure.DataJdbcRepositoriesAutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.data.jdbc.core.convert.JdbcConverter
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import org.springframework.data.jdbc.core.dialect.JdbcDialect
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration
import org.springframework.data.jdbc.repository.config.JdbcConfiguration
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations
import org.springframework.transaction.PlatformTransactionManager
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcReadingConverter
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcWritingConverter

// Spring Boot builds JdbcCustomConversions with no converters of a service, so this one takes its place on the same conditions.
@AutoConfiguration(
    after = [JdbcTemplateAutoConfiguration::class, DataSourceTransactionManagerAutoConfiguration::class],
    before = [DataJdbcRepositoriesAutoConfiguration::class],
)
@ConditionalOnClass(TypedJdbcReadingConverter::class, DataJdbcRepositoriesAutoConfiguration::class)
@ConditionalOnBean(NamedParameterJdbcOperations::class, PlatformTransactionManager::class)
@ConditionalOnBooleanProperty(name = ["spring.data.jdbc.repositories.enabled"], matchIfMissing = true)
@ConditionalOnMissingBean(AbstractJdbcConfiguration::class)
public class TypedDataJdbcAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public fun jdbcCustomConversions(
        jdbcDialect: JdbcDialect,
        jdbcConverter: ObjectProvider<JdbcConverter>,
    ): JdbcCustomConversions {
        // The converter of JDBC is built from these conversions, so the converters take its service on first use.
        val supplier = { jdbcConverter.getObject().conversionService }
        val converters = listOf(TypedJdbcReadingConverter(supplier), TypedJdbcWritingConverter(supplier))

        return JdbcConfiguration.createCustomConversions(jdbcDialect, converters)
    }
}
