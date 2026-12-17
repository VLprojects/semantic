package pro.vlprojects.semantic.type.simple.spring.acceptance

import org.springframework.amqp.core.Queue
import org.springframework.amqp.rabbit.annotation.EnableRabbit
import org.springframework.amqp.rabbit.annotation.RabbitListenerConfigurer
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.messaging.handler.annotation.support.DefaultMessageHandlerMethodFactory
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter

@EnableRabbit
@Configuration(proxyBeanMethods = false)
class RabbitConfiguration : RabbitListenerConfigurer {

    @Bean
    fun connectionFactory() = Broker.createConnectionFactory()

    @Bean
    fun rabbitAdmin(connectionFactory: ConnectionFactory) = RabbitAdmin(connectionFactory)

    // Durable: RabbitMQ 4.3 denies transient queues that are not exclusive.
    @Bean
    fun cartQueue() = Queue(QUEUE, true, false, true)

    @Bean
    fun rabbitTemplate(connectionFactory: ConnectionFactory) = RabbitTemplate(connectionFactory)

    @Bean
    fun rabbitListenerContainerFactory(connectionFactory: ConnectionFactory) = SimpleRabbitListenerContainerFactory()
        .apply { setConnectionFactory(connectionFactory) }

    @Bean
    fun cartQueueListener() = CartQueueListener()

    override fun configureRabbitListeners(registrar: RabbitListenerEndpointRegistrar) {
        val conversionService = DefaultFormattingConversionService()
        conversionService.addConverter(TypedBoxingConverter { conversionService })

        val messageHandlerMethodFactory = DefaultMessageHandlerMethodFactory()
        messageHandlerMethodFactory.setConversionService(conversionService)
        messageHandlerMethodFactory.afterPropertiesSet()
        registrar.setMessageHandlerMethodFactory(messageHandlerMethodFactory)
    }

    companion object {

        const val QUEUE = "semantic.type.carts"
    }
}
