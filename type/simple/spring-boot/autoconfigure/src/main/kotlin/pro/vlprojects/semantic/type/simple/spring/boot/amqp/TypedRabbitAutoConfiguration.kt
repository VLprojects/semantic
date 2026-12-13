package pro.vlprojects.semantic.type.simple.spring.boot.amqp

import org.springframework.amqp.rabbit.annotation.RabbitListenerConfigurer
import org.springframework.beans.factory.BeanFactory
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter

@AutoConfiguration
@ConditionalOnClass(TypedBoxingConverter::class, RabbitListenerConfigurer::class)
public class TypedRabbitAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public fun typedRabbitListenerConfigurer(beanFactory: BeanFactory): TypedRabbitListenerConfigurer =
        TypedRabbitListenerConfigurer(beanFactory)
}
