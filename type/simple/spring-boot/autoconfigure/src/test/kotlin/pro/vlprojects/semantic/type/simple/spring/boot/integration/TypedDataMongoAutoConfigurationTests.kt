package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.assertj.core.api.Assertions.assertThat
import org.bson.types.Decimal128
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.data.mongodb.core.convert.MappingMongoConverter
import org.springframework.data.mongodb.core.convert.MongoCustomConversions
import pro.vlprojects.semantic.type.simple.spring.boot.data.mongodb.TypedDataMongoAutoConfiguration
import pro.vlprojects.semantic.type.simple.spring.data.mongodb.TypedMongoReadingConverter
import java.math.BigDecimal
import java.util.UUID

class TypedDataMongoAutoConfigurationTests {

    // The client of MongoDB connects on the first command, so the context never reaches the database.
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(
            AutoConfigurations.of(
                TypedDataMongoAutoConfiguration::class.java,
                DataMongoAutoConfiguration::class.java,
                MongoAutoConfiguration::class.java,
            ),
        )

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `registers typed converters in the conversions of MongoDB`() {
        contextRunner.run { context ->
            val conversions = context.getBean(MongoCustomConversions::class.java)

            assertThat(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java)).isTrue()
            assertThat(conversions.getCustomWriteTarget(CartId::class.java)).contains(Any::class.java)
            assertThat(conversions.simpleTypeHolder.isSimpleType(CartId::class.java)).isTrue()
        }
    }

    @Test
    fun `reads and writes a typed value through the converter of MongoDB`() {
        contextRunner.run { context ->
            val converter = context.getBean(MappingMongoConverter::class.java)

            val read = converter.conversionService.convert(uuid, CartId::class.java)
            val written = converter.convertToMongoType(CartId.of(uuid))

            assertThat(read).isEqualTo(CartId.of(uuid))
            assertThat(written).isEqualTo(converter.convertToMongoType(uuid))
        }
    }

    @Test
    fun `keeps the representation of BigDecimal set in the properties`() {
        contextRunner
            .withPropertyValues("spring.data.mongodb.representation.big-decimal=decimal128")
            .run { context ->
                val conversions = context.getBean(MongoCustomConversions::class.java)

                assertThat(conversions.getCustomWriteTarget(BigDecimal::class.java)).contains(Decimal128::class.java)
            }
    }

    @Test
    fun `backs off when the service declares its own conversions`() {
        val conversions = MongoCustomConversions(emptyList<Any>())

        contextRunner
            .withBean(MongoCustomConversions::class.java, { conversions })
            .run { context ->
                assertThat(context).getBean(MongoCustomConversions::class.java).isSameAs(conversions)
            }
    }

    @Test
    fun `registers no typed converters without the module of MongoDB`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(TypedMongoReadingConverter::class.java))
            .run { context ->
                val conversions = context.getBean(MongoCustomConversions::class.java)

                assertThat(conversions.hasCustomReadTarget(UUID::class.java, CartId::class.java)).isFalse()
            }
    }
}
