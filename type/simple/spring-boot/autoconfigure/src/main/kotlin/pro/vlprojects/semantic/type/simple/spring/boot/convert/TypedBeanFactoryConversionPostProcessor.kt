package pro.vlprojects.semantic.type.simple.spring.boot.convert

import org.springframework.beans.factory.config.BeanFactoryPostProcessor
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.core.convert.support.ConfigurableConversionService
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter

// @Value converts with the conversion service of the bean factory, and Spring Boot adds no converter beans to it.
public class TypedBeanFactoryConversionPostProcessor : BeanFactoryPostProcessor {

    override fun postProcessBeanFactory(beanFactory: ConfigurableListableBeanFactory) {
        val conversionService = beanFactory.conversionService

        when (conversionService) {
            is ConfigurableConversionService -> register(conversionService)
            else -> Unit
        }
    }

    private fun register(conversionService: ConfigurableConversionService) {
        conversionService.addConverter(TypedBoxingConverter { conversionService })
        conversionService.addConverter(TypedUnboxingConverter { conversionService })
    }
}
