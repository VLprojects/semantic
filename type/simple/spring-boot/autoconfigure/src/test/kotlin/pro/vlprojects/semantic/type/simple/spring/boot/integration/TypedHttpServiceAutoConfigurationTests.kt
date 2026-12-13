package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.http.MediaType
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter
import pro.vlprojects.semantic.type.simple.spring.boot.http.TypedHttpServiceAutoConfiguration
import pro.vlprojects.semantic.type.simple.spring.boot.http.TypedHttpServiceGroupConfigurer
import java.util.UUID

class TypedHttpServiceAutoConfigurationTests {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(TypedHttpServiceAutoConfiguration::class.java))

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `writes typed arguments of an HTTP service client as their values`() {
        contextRunner
            .withUserConfiguration(CartClientConfiguration::class.java)
            .run { context ->
                val client = context.getBean(CartClient::class.java)
                val server = context
                    .getBean(CartServer::class.java)
                    .server

                server
                    .expect(requestTo("http://localhost/carts/$uuid?quantity=3"))
                    .andRespond(withSuccess("cart", MediaType.TEXT_PLAIN))
                val cart = client.getCart(CartId.of(uuid), Quantity.of(3))

                assertThat(cart).isEqualTo("cart")
                server.verify()
            }
    }

    @Test
    fun `registers no configurer without the converters on the classpath`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(TypedUnboxingConverter::class.java))
            .run { context -> assertThat(context).doesNotHaveBean(TypedHttpServiceGroupConfigurer::class.java) }
    }
}
