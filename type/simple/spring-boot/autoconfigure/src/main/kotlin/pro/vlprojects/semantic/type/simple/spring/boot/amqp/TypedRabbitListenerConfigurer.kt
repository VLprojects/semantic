package pro.vlprojects.semantic.type.simple.spring.boot.amqp

import org.springframework.amqp.rabbit.annotation.RabbitListenerConfigurer
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar
import org.springframework.beans.factory.BeanFactory

public class TypedRabbitListenerConfigurer(
    private val beanFactory: BeanFactory,
) : RabbitListenerConfigurer {

    override fun configureRabbitListeners(registrar: RabbitListenerEndpointRegistrar) {
        TypedMessageHandlerMethodFactory(registrar, this.beanFactory)
            .let(registrar::setMessageHandlerMethodFactory)
    }
}
