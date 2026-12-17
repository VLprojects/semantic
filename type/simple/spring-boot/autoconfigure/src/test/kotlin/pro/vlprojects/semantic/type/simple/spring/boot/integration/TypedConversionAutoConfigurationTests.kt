package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration
import org.springframework.boot.convert.ApplicationConversionService
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.boot.test.context.runner.WebApplicationContextRunner
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration
import org.springframework.core.convert.ConversionService
import org.springframework.core.convert.support.DefaultConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter
import pro.vlprojects.semantic.type.simple.spring.boot.convert.TypedConversionAutoConfiguration
import java.util.UUID

class TypedConversionAutoConfigurationTests {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(TypedConversionAutoConfiguration::class.java))

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `registers typed converters`() {
        contextRunner.run { context ->
            assertThat(context)
                .hasSingleBean(TypedBoxingConverter::class.java)
                .hasSingleBean(TypedUnboxingConverter::class.java)
        }
    }

    @Test
    fun `binds typed configuration properties`() {
        contextRunner
            .withUserConfiguration(ShopConfiguration::class.java)
            .withPropertyValues("shop.cart-id=$uuid", "shop.quantities[$uuid]=3")
            .run { context ->
                val properties = context.getBean(ShopProperties::class.java)

                assertThat(properties.cartId).isEqualTo(CartId.of(uuid))
                assertThat(properties.quantities).isEqualTo(mapOf(CartId.of(uuid) to Quantity.of(3)))
            }
    }

    @Test
    fun `converts typed placeholders of a bean`() {
        contextRunner
            .withInitializer { context -> context.beanFactory.conversionService = ApplicationConversionService() }
            .withUserConfiguration(ShopSettings::class.java)
            .withPropertyValues("shop.default-cart-id=$uuid")
            .run { context ->
                val settings = context.getBean(ShopSettings::class.java)

                assertThat(settings.defaultCartId).isEqualTo(CartId.of(uuid))
            }
    }

    @Test
    fun `converts typed values in Spring MVC`() {
        WebApplicationContextRunner()
            .withConfiguration(
                AutoConfigurations.of(
                    TypedConversionAutoConfiguration::class.java,
                    WebMvcAutoConfiguration::class.java,
                    DispatcherServletAutoConfiguration::class.java,
                    HttpMessageConvertersAutoConfiguration::class.java,
                    PropertyPlaceholderAutoConfiguration::class.java,
                ),
            )
            .run { context ->
                val conversionService = context.getBean("mvcConversionService", ConversionService::class.java)

                assertThat(conversionService.convert("$uuid", CartId::class.java)).isEqualTo(CartId.of(uuid))
                assertThat(conversionService.convert(CartId.of(uuid), String::class.java)).isEqualTo("$uuid")
            }
    }

    @Test
    fun `backs off when the service declares its own converter`() {
        val converter = TypedBoxingConverter(DefaultConversionService::getSharedInstance)

        contextRunner
            .withBean(TypedBoxingConverter::class.java, { converter })
            .run { context ->
                assertThat(context).getBean(TypedBoxingConverter::class.java).isSameAs(converter)
            }
    }

    @Test
    fun `registers no converters without the converters on the classpath`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(TypedBoxingConverter::class.java))
            .run { context ->
                assertThat(context)
                    .doesNotHaveBean(TypedBoxingConverter::class.java)
                    .doesNotHaveBean(TypedUnboxingConverter::class.java)
            }
    }
}
