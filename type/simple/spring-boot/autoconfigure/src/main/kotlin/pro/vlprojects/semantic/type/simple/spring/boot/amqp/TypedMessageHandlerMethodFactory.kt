package pro.vlprojects.semantic.type.simple.spring.boot.amqp

import org.springframework.amqp.listener.adapter.AmqpMessageHandlerMethodFactory
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar
import org.springframework.amqp.support.converter.BytesToStringConverter
import org.springframework.beans.factory.BeanFactory
import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.messaging.converter.GenericMessageConverter
import org.springframework.messaging.handler.annotation.support.MessageHandlerMethodFactory
import org.springframework.messaging.handler.invocation.InvocableHandlerMethod
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import java.lang.reflect.Method
import java.nio.charset.StandardCharsets

// Lazy, as in Spring AMQP: other configurers may still add a validator and argument resolvers.
public class TypedMessageHandlerMethodFactory(
    private val registrar: RabbitListenerEndpointRegistrar,
    private val beanFactory: BeanFactory,
) : MessageHandlerMethodFactory {

    private val factory by lazy(::createFactory)

    override fun createInvocableHandlerMethod(bean: Any, method: Method): InvocableHandlerMethod = this.factory
        .createInvocableHandlerMethod(bean, method)

    private fun createFactory(): AmqpMessageHandlerMethodFactory {
        val conversionService = createConversionService()
        val factory = AmqpMessageHandlerMethodFactory()

        this.registrar.validator?.let(factory::setValidator)
        factory.setBeanFactory(this.beanFactory)
        factory.setConversionService(conversionService)
        factory.setCustomArgumentResolvers(this.registrar.customMethodArgumentResolvers.toList())
        factory.setMessageConverter(GenericMessageConverter(conversionService))
        factory.afterPropertiesSet()

        return factory
    }

    private fun createConversionService(): DefaultFormattingConversionService {
        val conversionService = DefaultFormattingConversionService()

        conversionService.addConverter(BytesToStringConverter(StandardCharsets.UTF_8))
        conversionService.addConverter(TypedBoxingConverter { conversionService })

        return conversionService
    }
}
