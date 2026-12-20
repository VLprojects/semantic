package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import pro.vlprojects.semantic.type.simple.jackson.SemanticTypeModule
import pro.vlprojects.semantic.type.simple.spring.boot.jackson.TypedJacksonAutoConfiguration
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

class TypedJacksonAutoConfigurationTests {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(
            AutoConfigurations.of(TypedJacksonAutoConfiguration::class.java, JacksonAutoConfiguration::class.java),
        )

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `registers the module of typed values`() {
        contextRunner.run { context ->
            assertThat(context).hasSingleBean(SemanticTypeModule::class.java)
        }
    }

    @Test
    fun `writes and reads a typed value without the service loader`() {
        contextRunner
            .withPropertyValues("spring.jackson.find-and-add-modules=false")
            .run { context ->
                val mapper = context.getBean(JsonMapper::class.java)

                assertThat(mapper.writeValueAsString(CartId.of(uuid))).isEqualTo("\"$uuid\"")
                assertThat(mapper.readValue("\"$uuid\"", CartId::class.java)).isEqualTo(CartId.of(uuid))
            }
    }

    @Test
    fun `backs off when the service declares its own module`() {
        val module = SemanticTypeModule()

        contextRunner
            .withBean(SemanticTypeModule::class.java, { module })
            .run { context ->
                assertThat(context).getBean(SemanticTypeModule::class.java).isSameAs(module)
            }
    }

    @Test
    fun `registers no module without the module on the classpath`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(SemanticTypeModule::class.java))
            .run { context ->
                assertThat(context).doesNotHaveBean(SemanticTypeModule::class.java)
            }
    }
}
