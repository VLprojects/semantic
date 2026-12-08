package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import javax.sql.DataSource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import pro.vlprojects.semantic.type.spring.data.jdbc.TypedJdbcConverters

@Configuration
@EnableJdbcRepositories
class JdbcConfiguration : AbstractJdbcConfiguration() {

    @Bean
    fun dataSource(): DataSource = Database.dataSource

    @Bean
    fun namedParameterJdbcTemplate(dataSource: DataSource) = NamedParameterJdbcTemplate(dataSource)

    @Bean
    fun transactionManager(dataSource: DataSource) = DataSourceTransactionManager(dataSource)

    override fun userConverters() = TypedJdbcConverters.getConvertersToRegister()
}
