package pro.vlprojects.semantic.type.simple.spring.acceptance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.amqp.core.Message
import org.springframework.amqp.core.MessagePostProcessor
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import java.util.UUID
import java.util.concurrent.TimeUnit

class TypedRabbitListenerTests {

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    @Test
    fun `receives a typed message header from RabbitMQ`() {
        val received = AnnotationConfigApplicationContext(RabbitConfiguration::class.java).use { context ->
            val template = context.getBean(RabbitTemplate::class.java)
            val listener = context.getBean(CartQueueListener::class.java)
            val cartIdHeader = MessagePostProcessor(::addCartId)

            template.convertAndSend(DEFAULT_EXCHANGE, RabbitConfiguration.QUEUE, "added", cartIdHeader)
            listener.received.get(10, TimeUnit.SECONDS)
        }

        assertEquals(CartId.of(uuid), received)
    }

    private fun addCartId(message: Message): Message {
        message.messageProperties.setHeader("cartId", "$uuid")

        return message
    }

    private companion object {

        const val DEFAULT_EXCHANGE = ""
    }
}
