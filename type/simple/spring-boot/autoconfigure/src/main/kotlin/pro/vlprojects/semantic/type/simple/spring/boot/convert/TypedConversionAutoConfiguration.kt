package pro.vlprojects.semantic.type.simple.spring.boot.convert

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.ConfigurationPropertiesBinding
import org.springframework.boot.convert.ApplicationConversionService
import org.springframework.context.annotation.Bean
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter

// A converter bean cannot tell which registry Spring Boot adds it to, so it delegates to the shared service.
@AutoConfiguration
@ConditionalOnClass(TypedBoxingConverter::class)
public class TypedConversionAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConfigurationPropertiesBinding
    public fun typedBoxingConverter(): TypedBoxingConverter =
        TypedBoxingConverter(ApplicationConversionService::getSharedInstance)

    @Bean
    @ConditionalOnMissingBean
    @ConfigurationPropertiesBinding
    public fun typedUnboxingConverter(): TypedUnboxingConverter =
        TypedUnboxingConverter(ApplicationConversionService::getSharedInstance)

    public companion object {

        // Static: a BeanFactoryPostProcessor runs before the configuration that declares it exists.
        @Bean
        @JvmStatic
        @ConditionalOnMissingBean
        public fun typedBeanFactoryConversionPostProcessor(): TypedBeanFactoryConversionPostProcessor =
            TypedBeanFactoryConversionPostProcessor()
    }
}
