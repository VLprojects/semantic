package pro.vlprojects.semantic.type.simple.spring.boot.http

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter

@AutoConfiguration
@ConditionalOnClass(TypedUnboxingConverter::class, RestClientHttpServiceGroupConfigurer::class)
public class TypedHttpServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public fun typedHttpServiceGroupConfigurer(): TypedHttpServiceGroupConfigurer = TypedHttpServiceGroupConfigurer()
}
