package pro.vlprojects.semantic.type.simple.spring.boot.integration

import javax.sql.DataSource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.data.jdbc.autoconfigure.DataJdbcRepositoriesAutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.data.core.TypeInformation
import org.springframework.data.jdbc.core.convert.JdbcConverter
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import org.springframework.data.jdbc.support.JdbcUtil
import org.springframework.jdbc.datasource.DriverManagerDataSource
import pro.vlprojects.semantic.type.simple.spring.boot.data.jdbc.TypedDataJdbcAutoConfiguration
import pro.vlprojects.semantic.type.simple.spring.data.jdbc.TypedJdbcReadingConverter
import java.util.UUID

class TypedDataJdbcAutoConfigurationTests {

    // The dialect comes from a property, so the context never connects to the database.
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(
            AutoConfigurations.of(
                TypedDataJdbcAutoConfiguration::class.java,
                DataJdbcRepositoriesAutoConfiguration::class.java,
                JdbcTemplateAutoConfiguration::class.java,
                DataSourceTransactionManagerAutoConfiguration::class.java,
            ),
        )
        .withUserConfiguration(ShopJdbcConfiguration::class.java)
        .withBean(DataSource::class.java, { DriverManagerDataSource("jdbc:postgresql://localhost/shop") })
        .withPropertyValues("spring.data.jdbc.dialect=postgresql")

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `registers typed converters in the conversions of JDBC`() {
        contextRunner.run { context ->
            val conversions = context.getBean(JdbcCustomConversions::class.java)

            assertThat(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java)).isTrue()
            assertThat(conversions.getCustomWriteTarget(CartId::class.java)).contains(Any::class.java)
            assertThat(conversions.simpleTypeHolder.isSimpleType(CartId::class.java)).isTrue()
        }
    }

    @Test
    fun `reads and writes a typed value through the converter of JDBC`() {
        contextRunner.run { context ->
            val converter = context.getBean(JdbcConverter::class.java)
            val cartIdType = TypeInformation.of(CartId::class.java)

            val read = converter.readValue(uuid, cartIdType)
            val written = converter.writeJdbcValue(CartId.of(uuid), cartIdType, JdbcUtil.TYPE_UNKNOWN)

            assertThat(read).isEqualTo(CartId.of(uuid))
            assertThat(written.value).isEqualTo(uuid)
        }
    }

    @Test
    fun `backs off when the service declares its own conversions`() {
        val conversions = JdbcCustomConversions()

        contextRunner
            .withBean(JdbcCustomConversions::class.java, { conversions })
            .run { context ->
                assertThat(context).getBean(JdbcCustomConversions::class.java).isSameAs(conversions)
            }
    }

    @Test
    fun `registers no typed converters without the module of JDBC`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(TypedJdbcReadingConverter::class.java))
            .run { context ->
                val conversions = context.getBean(JdbcCustomConversions::class.java)

                assertThat(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java)).isFalse()
            }
    }

    @Test
    fun `registers no conversions with the repositories of JDBC turned off`() {
        contextRunner
            .withPropertyValues("spring.data.jdbc.repositories.enabled=false")
            .run { context ->
                assertThat(context).doesNotHaveBean(JdbcCustomConversions::class.java)
            }
    }
}
