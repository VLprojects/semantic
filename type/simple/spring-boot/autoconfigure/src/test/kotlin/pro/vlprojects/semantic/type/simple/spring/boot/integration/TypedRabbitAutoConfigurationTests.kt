package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.messaging.support.MessageBuilder
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.boot.amqp.TypedRabbitAutoConfiguration
import pro.vlprojects.semantic.type.simple.spring.boot.amqp.TypedRabbitListenerConfigurer
import java.util.UUID

class TypedRabbitAutoConfigurationTests {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(TypedRabbitAutoConfiguration::class.java))

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `resolves a typed header of a listener`() {
        contextRunner.run { context ->
            val registrar = RabbitListenerEndpointRegistrar()
            val method = CartListener::class.java.getMethod("receive", String::class.java, CartId::class.java)
            val message = MessageBuilder
                .withPayload("added")
                .setHeader("cartId", "$uuid")
                .build()

            context
                .getBean(TypedRabbitListenerConfigurer::class.java)
                .configureRabbitListeners(registrar)
            val result = registrar.messageHandlerMethodFactory!!
                .createInvocableHandlerMethod(CartListener(), method)
                .invoke(message)

            assertThat(result).isEqualTo("added: $uuid")
        }
    }

    @Test
    fun `registers no configurer without the converters on the classpath`() {
        contextRunner
            .withClassLoader(FilteredClassLoader(TypedBoxingConverter::class.java))
            .run { context -> assertThat(context).doesNotHaveBean(TypedRabbitListenerConfigurer::class.java) }
    }
}
