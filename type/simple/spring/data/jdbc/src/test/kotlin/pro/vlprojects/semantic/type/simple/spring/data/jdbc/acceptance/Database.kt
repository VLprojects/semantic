package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import org.postgresql.ds.PGSimpleDataSource
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator
import org.testcontainers.postgresql.PostgreSQLContainer

object Database {

    private val postgres = PostgreSQLContainer("postgres:16.3")
        .withReuse(true)
        .apply { start() }

    val dataSource = PGSimpleDataSource()
        .apply {
            setURL(postgres.jdbcUrl)
            user = postgres.username
            password = postgres.password
        }
        .also { dataSource ->
            ClassPathResource("schema.sql")
                .let(::ResourceDatabasePopulator)
                .execute(dataSource)
        }
}
