package pro.vlprojects.semantic.type.simple.spring.acceptance

import org.springframework.amqp.rabbit.connection.CachingConnectionFactory
import org.testcontainers.rabbitmq.RabbitMQContainer

object Broker {

    private val rabbit = RabbitMQContainer("rabbitmq:4.3.2-management-alpine")
        .withReuse(true)
        .apply { start() }

    fun createConnectionFactory() = CachingConnectionFactory(rabbit.host, rabbit.amqpPort)
        .apply {
            username = rabbit.adminUsername
            setPassword(rabbit.adminPassword)
        }
}
